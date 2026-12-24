// © 2026 Dujani. Todos los derechos reservados.
//! Fase 115: nucleo Rust de FENXI, puntos 1 a 4 aprobados.
//! 1. Algoritmos de mercado y noticias (media/desviacion de series).
//! 2. Calculos de mercado, senales y riesgo (EMA, RSI, correlacion).
//! 3. Procesamiento y filtrado de noticias (palabra con frontera).
//! 4. Vigilancia y alertas (puntuacion Z de anomalias).
//! Misma matematica y mismas reglas que el codigo Kotlin anterior:
//! sin dato suficiente se devuelve NaN/vacio y la app lo declara,
//! nunca se inventa un numero. La interfaz no cambia.

use jni::objects::{JClass, JDoubleArray, JObject, JString};
use jni::sys::{jboolean, jdouble, jint, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;

// ---------- Matematica pura (probada con cargo test) ----------

pub fn media(v: &[f64]) -> f64 {
    if v.is_empty() {
        0.0
    } else {
        v.iter().sum::<f64>() / v.len() as f64
    }
}

/// Desviacion poblacional, igual que el Kotlin anterior (divide /n).
pub fn desviacion(v: &[f64]) -> f64 {
    if v.len() < 2 {
        return 0.0;
    }
    let m = media(v);
    (v.iter().map(|x| (x - m) * (x - m)).sum::<f64>() / v.len() as f64).sqrt()
}

/// Correlacion de Pearson sobre las ultimas n muestras comunes.
/// None si menos de 20 o denominador cero (se declara sin dato).
pub fn correlacion(a: &[f64], b: &[f64]) -> Option<f64> {
    let n = a.len().min(b.len());
    if n < 20 {
        return None;
    }
    let x = &a[a.len() - n..];
    let y = &b[b.len() - n..];
    let mx = media(x);
    let my = media(y);
    let num: f64 = x.iter().zip(y).map(|(xi, yi)| (xi - mx) * (yi - my)).sum();
    let den = (x.iter().map(|xi| (xi - mx).powi(2)).sum::<f64>()
        * y.iter().map(|yi| (yi - my).powi(2)).sum::<f64>())
    .sqrt();
    if den == 0.0 {
        None
    } else {
        Some(num / den)
    }
}

/// Serie EMA completa: k = 2/(periodo+1), semilla = SMA del periodo.
pub fn serie_ema(cierres: &[f64], periodo: usize) -> Vec<f64> {
    if periodo == 0 || cierres.len() < periodo {
        return Vec::new();
    }
    let k = 2.0 / (periodo as f64 + 1.0);
    let mut ema = media(&cierres[..periodo]);
    let mut salida = Vec::with_capacity(cierres.len() - periodo + 1);
    salida.push(ema);
    for &c in &cierres[periodo..] {
        ema = c * k + ema * (1.0 - k);
        salida.push(ema);
    }
    salida
}

/// RSI de Wilder; None sin muestras suficientes.
pub fn rsi(cierres: &[f64], periodo: usize) -> Option<f64> {
    if periodo == 0 || cierres.len() < periodo + 1 {
        return None;
    }
    let mut ganancia = 0.0;
    let mut perdida = 0.0;
    for i in 1..=periodo {
        let cambio = cierres[i] - cierres[i - 1];
        if cambio >= 0.0 {
            ganancia += cambio;
        } else {
            perdida -= cambio;
        }
    }
    ganancia /= periodo as f64;
    perdida /= periodo as f64;
    for i in periodo + 1..cierres.len() {
        let cambio = cierres[i] - cierres[i - 1];
        ganancia = (ganancia * (periodo as f64 - 1.0) + cambio.max(0.0)) / periodo as f64;
        perdida = (perdida * (periodo as f64 - 1.0) + (-cambio).max(0.0)) / periodo as f64;
    }
    if perdida == 0.0 {
        return Some(if ganancia == 0.0 { 50.0 } else { 100.0 });
    }
    let rs = ganancia / perdida;
    Some(100.0 - 100.0 / (1.0 + rs))
}

/// Puntuacion Z del valor actual frente a su historial (vigilancia).
/// None con menos de 5 muestras o desviacion cero/NaN.
pub fn puntuacion_z(historial: &[f64], actual: f64) -> Option<f64> {
    if historial.len() < 5 {
        return None;
    }
    let m = media(historial);
    let varianza =
        historial.iter().map(|x| (x - m) * (x - m)).sum::<f64>() / historial.len() as f64;
    let desv = varianza.sqrt();
    if desv <= 0.0 || desv.is_nan() {
        return None;
    }
    Some((actual - m) / desv)
}

fn es_palabra(c: u8) -> bool {
    c.is_ascii_lowercase() || c.is_ascii_digit()
}

/// True si alguna palabra aparece con frontera [a-z0-9] a ambos
/// lados, igual que el regex (?<![a-z0-9])palabra(?![a-z0-9])
/// anterior sobre texto ya normalizado sin acentos en minusculas.
pub fn contiene_palabra(texto: &str, palabras: &[&str]) -> bool {
    let t = texto.as_bytes();
    palabras.iter().any(|p| {
        if p.is_empty() || p.len() > t.len() {
            return false;
        }
        let pb = p.as_bytes();
        (0..=t.len() - pb.len()).any(|i| {
            &t[i..i + pb.len()] == pb
                && (i == 0 || !es_palabra(t[i - 1]))
                && (i + pb.len() == t.len() || !es_palabra(t[i + pb.len()]))
        })
    })
}

/// Minusculas sin acentos para noticias: quita diacriticos
/// latinos y marcas combinantes, igual que Normalizer NFD +
/// quitar Mn en el Kotlin anterior para texto de noticias.
pub fn sin_acentos(texto: &str) -> String {
    let mut salida = String::with_capacity(texto.len());
    for c in texto.chars() {
        for m in c.to_lowercase() {
            match m {
                '\u{0300}'..='\u{036f}' => {}
                'á' | 'à' | 'ä' | 'â' | 'ã' | 'å' | 'ā' => salida.push('a'),
                'é' | 'è' | 'ë' | 'ê' | 'ē' => salida.push('e'),
                'í' | 'ì' | 'ï' | 'î' | 'ī' => salida.push('i'),
                'ó' | 'ò' | 'ö' | 'ô' | 'õ' | 'ō' => salida.push('o'),
                'ú' | 'ù' | 'ü' | 'û' | 'ū' => salida.push('u'),
                'ñ' => salida.push('n'),
                'ç' => salida.push('c'),
                'ý' | 'ÿ' => salida.push('y'),
                _ => salida.push(m),
            }
        }
    }
    salida
}

// ---------- Puente JNI (MotorRust115) ----------

fn leer(env: &JNIEnv<'_>, arr: &JDoubleArray<'_>) -> Vec<f64> {
    let n = env.get_array_length(arr).unwrap_or(0).max(0) as usize;
    let mut buf = vec![0.0f64; n];
    if n > 0 {
        let _ = env.get_double_array_region(arr, 0, &mut buf);
    }
    buf
}

fn escribir<'a>(env: &mut JNIEnv<'a>, valores: &[f64]) -> JObject<'a> {
    match env.new_double_array(valores.len() as i32) {
        Ok(arr) => {
            let _ = env.set_double_array_region(&arr, 0, valores);
            arr.into()
        }
        Err(_) => JObject::null(),
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_mediaDesviacionRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    valores: JDoubleArray<'local>,
) -> JObject<'local> {
    let v = leer(&env, &valores);
    escribir(&mut env, &[media(&v), desviacion(&v)])
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_correlacionRust(
    env: JNIEnv,
    _clase: JClass,
    a: JDoubleArray,
    b: JDoubleArray,
) -> jdouble {
    correlacion(&leer(&env, &a), &leer(&env, &b)).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_serieEmaRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    cierres: JDoubleArray<'local>,
    periodo: jint,
) -> JObject<'local> {
    let v = leer(&env, &cierres);
    let salida = if periodo <= 0 {
        Vec::new()
    } else {
        serie_ema(&v, periodo as usize)
    };
    escribir(&mut env, &salida)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_rsiRust(
    env: JNIEnv,
    _clase: JClass,
    cierres: JDoubleArray,
    periodo: jint,
) -> jdouble {
    if periodo <= 0 {
        return f64::NAN;
    }
    rsi(&leer(&env, &cierres), periodo as usize).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_puntuacionZRust(
    env: JNIEnv,
    _clase: JClass,
    historial: JDoubleArray,
    actual: jdouble,
) -> jdouble {
    puntuacion_z(&leer(&env, &historial), actual).unwrap_or(f64::NAN)
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_contienePalabraRust(
    mut env: JNIEnv,
    _clase: JClass,
    texto: JString,
    palabras_unidas: JString,
) -> jboolean {
    let texto: String = env.get_string(&texto).map(Into::into).unwrap_or_default();
    let unidas: String = env
        .get_string(&palabras_unidas)
        .map(Into::into)
        .unwrap_or_default();
    let palabras: Vec<&str> = unidas.split('\n').collect();
    if contiene_palabra(&texto, &palabras) {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_com_dujani_fenxi_nucleo_MotorRust115_sinAcentosRust<'local>(
    mut env: JNIEnv<'local>,
    _clase: JClass<'local>,
    texto: JString<'local>,
) -> JObject<'local> {
    let texto: String = env.get_string(&texto).map(Into::into).unwrap_or_default();
    match env.new_string(sin_acentos(&texto)) {
        Ok(s) => s.into(),
        Err(_) => JObject::null(),
    }
}

#[cfg(test)]
mod pruebas {
    use super::*;

    #[test]
    fn media_y_desviacion() {
        assert_eq!(media(&[]), 0.0);
        assert_eq!(media(&[1.0, 2.0, 3.0]), 2.0);
        assert!((desviacion(&[2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0]) - 2.0).abs() < 1e-9);
        assert_eq!(desviacion(&[5.0]), 0.0);
    }

    #[test]
    fn correlacion_perfecta_y_sin_dato() {
        let a: Vec<f64> = (0..30).map(|i| i as f64).collect();
        let b: Vec<f64> = a.iter().map(|x| x * 2.0 + 1.0).collect();
        assert!((correlacion(&a, &b).unwrap() - 1.0).abs() < 1e-9);
        assert!(correlacion(&a[..10], &b[..10]).is_none());
        assert!(correlacion(&vec![1.0; 30], &b).is_none());
    }

    #[test]
    fn ema_y_rsi() {
        let c: Vec<f64> = (1..=30).map(|i| i as f64).collect();
        let ema = serie_ema(&c, 12);
        assert_eq!(ema.len(), 19);
        assert!((ema[0] - 6.5).abs() < 1e-9);
        assert!(serie_ema(&c[..5], 12).is_empty());
        assert_eq!(rsi(&c, 14), Some(100.0));
        assert_eq!(rsi(&vec![10.0; 30], 14), Some(50.0));
        assert!(rsi(&c[..10], 14).is_none());
    }

    #[test]
    fn z_vigilancia() {
        let h = vec![1.0, 2.0, 3.0, 4.0, 5.0];
        let z = puntuacion_z(&h, 5.0).unwrap();
        assert!((z - 2.0 / 2f64.sqrt()).abs() < 1e-9);
        assert!(puntuacion_z(&h[..4], 5.0).is_none());
        assert!(puntuacion_z(&vec![3.0; 6], 3.0).is_none());
    }

    #[test]
    fn sin_acentos_noticias() {
        assert_eq!(sin_acentos("Fútbol y BIENESTAR ñandú"),
            "futbol y bienestar nandu");
        assert_eq!(sin_acentos("cafe\u{0301}"), "cafe");
    }

    #[test]
    fn filtro_noticias_frontera() {
        assert!(contiene_palabra("el futbol de hoy", &["futbol"]));
        assert!(!contiene_palabra("futbolero total", &["futbol"]));
        assert!(contiene_palabra("salida a bolsa de kraken", &["salida a bolsa"]));
        assert!(!contiene_palabra("bitcoin sube", &["futbol", "yoga"]));
        assert!(contiene_palabra("gol en el minuto 90", &["gol"]));
        assert!(!contiene_palabra("goleada historica", &["gol"]));
    }
}
