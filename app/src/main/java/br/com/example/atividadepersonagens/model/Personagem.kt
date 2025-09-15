package br.com.example.atividadepersonagens.model

data class Personagem(
    val id: Int,
    val nome: String,
    val especie: String,
    val raca: String,
    val classe: String,
    val nivel: Int
)
