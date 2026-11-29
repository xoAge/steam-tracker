package io.github.xoage.steamtracker.domain;

/** Цена игры в минимальных единицах валюты (копейки, центы).*/
public record Price(int initial, int finalPrice, int discountPercent, String currency) {
}
