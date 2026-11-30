package io.github.xoage.steamtracker.spike;

/**
 * Параметры детектора
 * @param threshold        порог z-score, начиная с которого значение считается всплеском
 * @param minPoints        минимум точек истории, иначе вердикт «мало данных»
 * @param relativeStdFloor нижняя граница отклонения как доля от среднего
 * @param absoluteStdFloor нижняя граница отклонения в единицах метрики
 */
public record SpikeSettings(double threshold, int minPoints, double relativeStdFloor, double absoluteStdFloor) {
}
