"""
Л.Р. №6. Навчання моделі класифікації руху для Smart Lamp Controller.

Модель приймає «вікно» акселерометра: 20 вимірів (1 секунда при 20 Гц),
підготовлене в додатку функцією ActivityFeatures.toModelInput():
    - 19 різниць між сусідніми вимірами по осях X, Y, Z (поділені на g)  -> 57 чисел
    - 20 значень модуля прискорення |a| (поділені на g)                   -> 20 чисел
    разом 77 чисел, тензор float32 [1, 77].

Вихід: тензор float32 [1, 4] — ймовірності класів
    0 Спокій, 1 Ходьба, 2 Біг, 3 Аномалія (падіння / удар).

Навчальні дані синтетичні: генеруються з фізичної моделі руху (поворот вектора
гравітації з певною амплітудою та частотою + шум), бо в емуляторі немає реальних
записів ходьби чи бігу.

Запуск:  python3 train_activity_model.py   ->  activity_model.tflite
"""
import numpy as np
import tensorflow as tf

G = 9.81
WINDOW = 20          # вимірів у вікні
RATE_HZ = 20         # частота вибірки в додатку
CLASSES = ["Спокій", "Ходьба", "Біг", "Аномалія"]
rng = np.random.default_rng(22)


def random_unit():
    v = rng.normal(size=3)
    return v / np.linalg.norm(v)


def rotate(v, axis, angle):
    """Поворот вектора v навколо осі axis на кут angle (формула Родрігеса)."""
    axis = axis / np.linalg.norm(axis)
    return (v * np.cos(angle) + np.cross(axis, v) * np.sin(angle)
            + axis * np.dot(axis, v) * (1 - np.cos(angle)))


def orientation_motion(amp_deg, freq_hz, bob, ramp=False):
    """Вікно, де телефон хитається (або повертається) з амплітудою amp_deg."""
    g = random_unit() * G
    axis = random_unit()
    t = np.arange(WINDOW) / RATE_HZ
    phase = rng.uniform(0, 2 * np.pi)
    out = []
    for ti in t:
        if ramp:   # плавний поворот в один бік (повзунок в емуляторі)
            angle = np.radians(amp_deg) * (ti / t[-1] - 0.5)
        else:      # коливання (крок / біг)
            angle = np.radians(amp_deg) * np.sin(2 * np.pi * freq_hz * ti + phase)
        v = rotate(g, axis, angle)
        v = v * (1 + bob * np.sin(2 * np.pi * freq_hz * 2 * ti + phase) / G)
        out.append(v)
    return np.array(out)


def sample(label):
    if label == 0:   # Спокій
        w = np.repeat((random_unit() * G)[None, :], WINDOW, axis=0)
        if rng.random() < 0.3:   # дуже повільний дрейф
            w = orientation_motion(rng.uniform(0, 4), 0.2, 0, ramp=True)
        noise = 0.05
    elif label == 1:  # Ходьба
        ramp = rng.random() < 0.4
        amp = rng.uniform(12, 40) if not ramp else rng.uniform(15, 55)
        w = orientation_motion(amp, rng.uniform(0.6, 2.2), rng.uniform(0.3, 2.0), ramp)
        noise = 0.12
    elif label == 2:  # Біг
        ramp = rng.random() < 0.4
        amp = rng.uniform(50, 120) if not ramp else rng.uniform(90, 200)
        w = orientation_motion(amp, rng.uniform(1.8, 3.8), rng.uniform(2.0, 6.0), ramp)
        noise = 0.25
    else:             # Аномалія: вільне падіння або удар
        base = sample(rng.integers(0, 2))
        w = base.copy()
        start = rng.integers(0, WINDOW)          # падіння може бути на початку, в середині чи в кінці вікна
        length = rng.integers(1, 10)
        if rng.random() < 0.5:   # вільне падіння: |a| майже 0
            w[start:start + length] *= rng.uniform(0.0, 0.25)
        else:                    # удар: короткі піки 2–4 g
            for k in range(start, min(WINDOW, start + rng.integers(1, 4))):
                w[k] = random_unit() * G * rng.uniform(2.0, 4.0)
        return w
    return w + rng.normal(scale=noise, size=w.shape)


def features(window):
    """Те саме перетворення, що й ActivityFeatures.toModelInput() у Kotlin."""
    w = window / G
    deltas = np.diff(w, axis=0).reshape(-1)          # 19 * 3 = 57
    magnitude = np.linalg.norm(w, axis=1)            # 20
    return np.concatenate([deltas, magnitude]).astype(np.float32)


def dataset(n_per_class):
    xs, ys = [], []
    for label in range(len(CLASSES)):
        for _ in range(n_per_class):
            xs.append(features(sample(label)))
            ys.append(label)
    xs, ys = np.array(xs), np.array(ys)
    idx = rng.permutation(len(xs))
    return xs[idx], ys[idx]


if __name__ == "__main__":
    x_train, y_train = dataset(6000)
    x_test, y_test = dataset(800)

    model = tf.keras.Sequential([
        tf.keras.layers.Input(shape=(77,), name="sensor_window"),
        tf.keras.layers.Dense(64, activation="relu"),
        tf.keras.layers.Dense(32, activation="relu"),
        tf.keras.layers.Dense(len(CLASSES), activation="softmax", name="probabilities"),
    ])
    model.compile(optimizer="adam", loss="sparse_categorical_crossentropy", metrics=["accuracy"])
    model.fit(x_train, y_train, epochs=25, batch_size=64, validation_split=0.1, verbose=2)
    loss, acc = model.evaluate(x_test, y_test, verbose=0)
    print(f"Точність на тестових даних: {acc:.3f}")

    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    tflite_model = converter.convert()
    with open("activity_model.tflite", "wb") as f:
        f.write(tflite_model)
    print(f"Збережено activity_model.tflite ({len(tflite_model) / 1024:.1f} КБ)")
