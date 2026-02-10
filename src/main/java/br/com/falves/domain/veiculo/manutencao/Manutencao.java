/**
 * @author falvesmac
 */

package br.com.falves.domain.veiculo.manutencao;

import br.com.falves.domain.documento.Documento;
import br.com.falves.domain.veiculo.Veiculo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tb_manutencao")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Manutencao {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Enumerated(EnumType.STRING)
    private CategoriaManutencao categoria;

    @Enumerated(EnumType.STRING)
    private StatusManutencao status;

    private int kmRealizada;
    private int kmAgendada;
    private LocalDate data;
    private BigDecimal custo;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "manutencao_id")
    private List<Documento> anexos = new ArrayList<>();
}