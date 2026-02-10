/**
 * @author falvesmac
 */

package br.com.falves.domain.movimentacao;

import br.com.falves.domain.documento.Documento;
import br.com.falves.domain.motorista.Motorista;
import br.com.falves.domain.veiculo.Veiculo;
import br.com.falves.domain.viagem.Viagem;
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
@Table(name = "tb_movimentacao")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class Movimentacao {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "motorista_id")
    private Motorista motorista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viagem_id")
    private Viagem viagem;

    @Enumerated(EnumType.STRING)
    private TipoMovimentacao tipo;

    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private StatusMovimentacao status;

    @Enumerated(EnumType.STRING)
    private CategoriaMovimentacao categoria;

    private LocalDate vencimento;
    private LocalDate data;

    @Column(nullable = false)
    private String descricao;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "movimentacao_id")
    private List<Documento> comprovantes = new ArrayList<>();
}