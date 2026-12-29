package com.don.devilfruits.content;

public record FruitDefinition(String id, String type, String rarity, String vi, String en, String color) {
    public int rgb() { return 0xFF000000 | Integer.parseInt(color, 16); }
}
