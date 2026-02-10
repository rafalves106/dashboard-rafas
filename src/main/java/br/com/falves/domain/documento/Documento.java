package br.com.falves.domain.documento;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "tb_documento")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String numero;

    private LocalDate dataEmissao;

    private LocalDate dataVencimento;

    private String observacao;

    private String urlAnexo;
}