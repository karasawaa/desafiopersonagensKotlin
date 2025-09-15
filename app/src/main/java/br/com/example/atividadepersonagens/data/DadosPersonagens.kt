package br.com.example.atividadepersonagens.data

import br.com.example.atividadepersonagens.model.Personagem // Importe a classe Personagem

object DadosPersonagens {
    val listaPersonagens = listOf(
        Personagem(1, "Legolas", "Elfo", "Elfo da Floresta", "Ranger", 12),
        Personagem(2, "Gimli", "Anão", "Anão das Montanhas", "Guerreiro", 10),
        Personagem(3, "Gandalf", "Humano", "Istari (Mago)", "Mago", 20),
        Personagem(4, "Aragorn", "Humano", "Dúnadan", "Guerreiro/Ranger", 15),
        Personagem(5, "Frodo", "Hobbit", "Hobbit do Condado", "Ladino (Portador do Anel)", 5)
    )
}
