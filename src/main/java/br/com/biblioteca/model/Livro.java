package br.com.biblioteca.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "livros")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Título é obrigatório")
    private String titulo;

    @NotBlank(message = "Autor é obrigatório")
    private String autor;

    @Column(unique = true)
    @NotBlank(message = "ISBN é obrigatório")
    private String isbn;

    private String categoria;

    @Min(value = 0, message = "Quantidade total não pode ser negativa")
    private int quantidadeTotal;

    @Min(value = 0, message = "Quantidade disponível não pode ser negativa")
    private int quantidadeDisponivel;
}
