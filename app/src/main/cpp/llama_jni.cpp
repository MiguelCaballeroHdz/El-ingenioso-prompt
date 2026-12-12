// Sprint 3 — Puente JNI minimo a llama.cpp oficial (ggml-org, MIT,
// tag b13209 fijado; el fuente se baja con scripts/descargar-llama-cpp.*
// y NO va en git). Genera texto con Qwen3-0.6B GGUF en el telefono.
//
// Reglas de este puente:
// - Sin modelo, modelo corrupto o sin memoria: error claro en palabras
//   hacia Kotlin. Nunca se inventa una respuesta.
// - Cancelable: Kotlin pone la bandera y la generacion se detiene en el
//   siguiente token (y el decode en curso se aborta via callback).
// - Un solo motor a la vez por instancia; el mutex serializa cargar,
//   generar y liberar para no pisar el contexto desde dos hilos.

#include <jni.h>
#include <android/log.h>

#include <atomic>
#include <algorithm>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>

#include "llama.h"

#define LOG_TAG "ingenioso_llama"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

struct Motor {
    llama_model * modelo = nullptr;
    llama_context * ctx = nullptr;
    llama_sampler * sampler = nullptr;
    std::atomic<bool> cancelar{false};
    std::mutex mutex;
    std::string ultimo_error;
};

void log_llama(ggml_log_level nivel, const char * texto, void *) {
    if (nivel == GGML_LOG_LEVEL_ERROR) {
        LOGE("%s", texto);
    }
    // El resto se calla: el logcat no es lugar para el prompt del usuario.
}

bool abortar_si_cancelado(void * datos) {
    auto * motor = static_cast<Motor *>(datos);
    return motor != nullptr && motor->cancelar.load();
}

std::string a_utf8(JNIEnv * env, jstring texto) {
    if (texto == nullptr) return "";
    const char * chars = env->GetStringUTFChars(texto, nullptr);
    if (chars == nullptr) return "";
    std::string resultado(chars);
    env->ReleaseStringUTFChars(texto, chars);
    return resultado;
}

jstring a_jstring(JNIEnv * env, const std::string & texto) {
    return env->NewStringUTF(texto.c_str());
}

// Largo del prefijo UTF-8 completo: una pieza de token puede partir un
// caracter (la n con tilde, por ejemplo) y NewStringUTF con bytes
// incompletos es comportamiento indefinido. Solo se manda lo completo.
size_t prefijo_utf8_completo(const std::string & texto) {
    size_t i = texto.size();
    size_t retroceso = 0;
    while (i > 0 && retroceso < 4) {
        const unsigned char c = static_cast<unsigned char>(texto[i - 1]);
        if ((c & 0x80) == 0) return texto.size();          // ASCII al final
        if ((c & 0xC0) == 0xC0) {                          // inicio multibyte
            const size_t esperado = (c & 0xE0) == 0xC0 ? 2
                                  : (c & 0xF0) == 0xE0 ? 3 : 4;
            return (texto.size() - (i - 1) >= esperado) ? texto.size() : i - 1;
        }
        i--; retroceso++;
    }
    return texto.size();
}

Motor * desde_handle(jlong handle) {
    return reinterpret_cast<Motor *>(static_cast<intptr_t>(handle));
}

}  // namespace

extern "C" {

// Carga el modelo GGUF y crea contexto + sampler. Devuelve el handle
// (>0) o 0 si fallo; el motivo queda en nativeUltimoError.
JNIEXPORT jlong JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeCargar(
        JNIEnv * env, jobject, jstring ruta_j, jint n_ctx, jint hilos) {
    static std::once_flag una_vez;
    std::call_once(una_vez, [] {
        llama_log_set(log_llama, nullptr);
        llama_backend_init();
    });

    auto * motor = new Motor();
    const std::string ruta = a_utf8(env, ruta_j);

    llama_model_params params_modelo = llama_model_default_params();
    params_modelo.n_gpu_layers = 0;  // CPU: el POCO no se calienta de mas
    params_modelo.load_mode = LLAMA_LOAD_MODE_MMAP;
    motor->modelo = llama_model_load_from_file(ruta.c_str(), params_modelo);
    if (motor->modelo == nullptr) {
        motor->ultimo_error =
            "No pude cargar el modelo Qwen del telefono (archivo danado o "
            "sin memoria libre). Copialo de nuevo desde tu PC y reintenta.";
        LOGE("llama_model_load_from_file fallo: %s", ruta.c_str());
        // Se devuelve el motor sin modelo solo para leer el error; Kotlin
        // lo libera de inmediato con nativeLiberar.
        return static_cast<jlong>(reinterpret_cast<intptr_t>(motor));
    }

    llama_context_params params_ctx = llama_context_default_params();
    params_ctx.n_ctx = static_cast<uint32_t>(n_ctx > 0 ? n_ctx : 2048);
    params_ctx.n_batch = 512;
    params_ctx.n_ubatch = 512;
    params_ctx.n_threads = hilos > 0 ? hilos : 4;
    params_ctx.n_threads_batch = hilos > 0 ? hilos : 4;
    params_ctx.abort_callback = abortar_si_cancelado;
    params_ctx.abort_callback_data = motor;
    motor->ctx = llama_init_from_model(motor->modelo, params_ctx);
    if (motor->ctx == nullptr) {
        motor->ultimo_error =
            "El modelo Qwen cargo pero no hubo memoria para su contexto. "
            "Cierra apps pesadas y reintenta.";
        return static_cast<jlong>(reinterpret_cast<intptr_t>(motor));
    }

    // Sampler conservador para Qwen3 sin pensamiento (/no_think):
    // temp 0.7, top_p 0.8, top_k 20 (recomendacion de la tarjeta
    // oficial de Qwen3 para modo sin razonamiento).
    motor->sampler = llama_sampler_chain_init(llama_sampler_chain_default_params());
    llama_sampler_chain_add(motor->sampler, llama_sampler_init_top_k(20));
    llama_sampler_chain_add(motor->sampler, llama_sampler_init_top_p(0.8f, 1));
    llama_sampler_chain_add(motor->sampler, llama_sampler_init_temp(0.7f));
    llama_sampler_chain_add(motor->sampler, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    LOGI("Qwen cargado: ctx=%u hilos=%d", llama_n_ctx(motor->ctx), params_ctx.n_threads);
    return static_cast<jlong>(reinterpret_cast<intptr_t>(motor));
}

JNIEXPORT jboolean JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeListo(
        JNIEnv *, jobject, jlong handle) {
    Motor * motor = desde_handle(handle);
    return (motor != nullptr && motor->modelo != nullptr && motor->ctx != nullptr)
               ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jstring JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeUltimoError(
        JNIEnv * env, jobject, jlong handle) {
    Motor * motor = desde_handle(handle);
    if (motor == nullptr) return a_jstring(env, "Motor no inicializado.");
    return a_jstring(env, motor->ultimo_error);
}

// Genera la respuesta completa. Si receptor no es null, le avisa el
// texto parcial acumulado (metodo alToken(String)) tras cada token,
// para que la UI muestre la respuesta naciendo. Devuelve el texto
// final, o null si fallo/cancelo (motivo en nativeUltimoError).
JNIEXPORT jstring JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeGenerar(
        JNIEnv * env, jobject, jlong handle, jstring prompt_j, jint max_tokens,
        jobject receptor) {
    Motor * motor = desde_handle(handle);
    if (motor == nullptr || motor->modelo == nullptr || motor->ctx == nullptr) {
        if (motor != nullptr && motor->ultimo_error.empty()) {
            motor->ultimo_error = "El motor Qwen no esta cargado.";
        }
        return nullptr;
    }
    std::lock_guard<std::mutex> candado(motor->mutex);
    motor->cancelar.store(false);
    motor->ultimo_error.clear();

    const std::string prompt = a_utf8(env, prompt_j);
    const llama_vocab * vocab = llama_model_get_vocab(motor->modelo);

    // Tokenizar: parse_special=true porque el prompt trae ChatML
    // (<|im_start|>...) armado por el nucleo; la entrada del usuario ya
    // viene saneada sin tokens de control desde Kotlin.
    int32_t n_prompt = llama_tokenize(
        vocab, prompt.c_str(), static_cast<int32_t>(prompt.size()),
        nullptr, 0, /*add_special=*/false, /*parse_special=*/true);
    if (n_prompt >= 0) {
        motor->ultimo_error = "No pude leer el prompt para Qwen.";
        return nullptr;
    }
    std::vector<llama_token> tokens(static_cast<size_t>(-n_prompt));
    n_prompt = llama_tokenize(
        vocab, prompt.c_str(), static_cast<int32_t>(prompt.size()),
        tokens.data(), static_cast<int32_t>(tokens.size()),
        /*add_special=*/false, /*parse_special=*/true);
    if (n_prompt <= 0) {
        motor->ultimo_error = "No pude leer el prompt para Qwen.";
        return nullptr;
    }
    tokens.resize(static_cast<size_t>(n_prompt));

    const uint32_t n_ctx = llama_n_ctx(motor->ctx);
    if (static_cast<uint32_t>(n_prompt) + 16 >= n_ctx) {
        motor->ultimo_error =
            "La conversacion es demasiado larga para el contexto del "
            "modelo en este telefono.";
        return nullptr;
    }

    // Contexto limpio en cada turno: hoy no hay memoria entre turnos
    // (eso llega con el Maestro, Sprint 5) y asi nada se filtra de una
    // sesion a otra, ni de invitado a dueno.
    llama_memory_clear(llama_get_memory(motor->ctx), true);
    llama_sampler_reset(motor->sampler);

    llama_batch_ext * batch = llama_batch_ext_init(motor->ctx);
    if (batch == nullptr) {
        motor->ultimo_error = "Sin memoria para preparar la respuesta.";
        return nullptr;
    }

    // OJO: batch_ext NO pone la posicion solo; hay que fijarla por
    // token o todo el prompt cae en la posicion 0 y el modelo responde
    // basura (verificado en la VM contra Qwen real, 2026-12-11).
    auto procesar = [&](const std::vector<llama_token> & entrada,
                        llama_pos pos_inicial,
                        bool salida_en_ultimo) -> bool {
        llama_batch_ext_clear(batch);
        for (size_t i = 0; i < entrada.size(); i++) {
            const int32_t idx = llama_batch_ext_add_token(batch, 0, entrada[i]);
            if (idx < 0) return false;
            const llama_pos pos = pos_inicial + static_cast<llama_pos>(i);
            if (!llama_batch_ext_set_pos(batch, idx, &pos)) return false;
            const bool salida = salida_en_ultimo && i + 1 == entrada.size();
            llama_batch_ext_set_output_logits(batch, idx, salida);
        }
        return llama_process(motor->ctx, LLAMA_PROCESS_TYPE_DECODE, batch) == 0;
    };

    // El prompt se procesa en trozos del tamano del batch logico; solo
    // el ultimo token del ultimo trozo pide logits.
    std::string respuesta;
    bool ok = true;
    const size_t trozo = 512;
    for (size_t inicio = 0; inicio < tokens.size() && ok; inicio += trozo) {
        const size_t fin = std::min(inicio + trozo, tokens.size());
        std::vector<llama_token> parte(tokens.begin() + inicio, tokens.begin() + fin);
        ok = procesar(parte, static_cast<llama_pos>(inicio), fin == tokens.size());
    }
    if (!ok) {
        motor->ultimo_error = motor->cancelar.load()
            ? "Generacion cancelada."
            : "Qwen no pudo procesar el prompt (memoria o contexto).";
        llama_batch_ext_free(batch);
        return nullptr;
    }

    jclass clase_receptor = nullptr;
    jmethodID metodo_token = nullptr;
    if (receptor != nullptr) {
        clase_receptor = env->GetObjectClass(receptor);
        if (clase_receptor != nullptr) {
            metodo_token = env->GetMethodID(
                clase_receptor, "alToken", "(Ljava/lang/String;)V");
            if (metodo_token == nullptr) env->ExceptionClear();
        }
    }

    const int32_t tope = max_tokens > 0 ? max_tokens : 256;
    for (int32_t generados = 0; generados < tope; generados++) {
        if (motor->cancelar.load()) {
            motor->ultimo_error = "Generacion cancelada.";
            llama_batch_ext_free(batch);
            return nullptr;
        }
        const llama_token id = llama_sampler_sample(motor->sampler, motor->ctx, -1);
        if (llama_vocab_is_eog(vocab, id)) break;

        char pieza[256];
        const int32_t n = llama_token_to_piece(
            vocab, id, pieza, static_cast<int32_t>(sizeof(pieza)),
            /*lstrip=*/0, /*special=*/false);
        if (n > 0) {
            respuesta.append(pieza, static_cast<size_t>(n));
            if (metodo_token != nullptr) {
                const size_t completo = prefijo_utf8_completo(respuesta);
                jstring parcial = completo > 0
                    ? a_jstring(env, respuesta.substr(0, completo)) : nullptr;
                if (parcial != nullptr) {
                    env->CallVoidMethod(receptor, metodo_token, parcial);
                    env->DeleteLocalRef(parcial);
                    if (env->ExceptionCheck()) {
                        env->ExceptionClear();
                        metodo_token = nullptr;  // la UI fallo; seguir sin streaming
                    }
                }
            }
        }
        if (static_cast<uint32_t>(n_prompt + generados + 1) >= n_ctx) break;
        if (!procesar(std::vector<llama_token>{id},
                      static_cast<llama_pos>(n_prompt + generados), true)) {
            if (motor->cancelar.load()) {
                motor->ultimo_error = "Generacion cancelada.";
                llama_batch_ext_free(batch);
                return nullptr;
            }
            break;  // se entrega lo generado hasta aqui, sin inventar el resto
        }
    }

    llama_batch_ext_free(batch);
    respuesta.resize(prefijo_utf8_completo(respuesta));
    if (respuesta.empty()) {
        motor->ultimo_error = "Qwen no produjo respuesta esta vez. Reintenta.";
        return nullptr;
    }
    return a_jstring(env, respuesta);
}

JNIEXPORT void JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeCancelar(
        JNIEnv *, jobject, jlong handle) {
    Motor * motor = desde_handle(handle);
    if (motor != nullptr) motor->cancelar.store(true);
}

JNIEXPORT void JNICALL
Java_com_xalapa_gateboxlauncher_data_conversacion_MotorQwenLlama_nativeLiberar(
        JNIEnv *, jobject, jlong handle) {
    Motor * motor = desde_handle(handle);
    if (motor == nullptr) return;
    motor->cancelar.store(true);
    std::lock_guard<std::mutex> candado(motor->mutex);
    if (motor->sampler != nullptr) llama_sampler_free(motor->sampler);
    if (motor->ctx != nullptr) llama_free(motor->ctx);
    if (motor->modelo != nullptr) llama_model_free(motor->modelo);
    delete motor;
}

}  // extern "C"
