/**
 * @author falvesmac
 */

package br.com.falves.domain.viagem;

import br.com.falves.domain.documento.Documento;
import br.com.falves.domain.motorista.Motorista;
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
@Table(name = "tb_viagem")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class Viagem {

    @Id
    @Column(nullable = false)
    private UUID id;

    @Column(name = "local_saida_ida", nullable = false)
    private String localSaidaIda;

    @Column(name = "local_destino_ida", nullable = false)
    private String localDestinoIda;

    @Column(name = "local_saida_volta")
    private String localSaidaVolta;

    @Column(name = "local_destino_volta")
    private String localDestinoVolta;

    @Column(name = "horario_saida", nullable = false)
    private String horarioSaida;

    @Column(name = "horario_retorno")
    private String horarioRetorno;

    @Column(name = "data_saida", nullable = false)
    private LocalDate dataSaida;

    @Column(name = "data_retorno")
    private LocalDate dataRetorno;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "viagem_id")
    private List<Parada> paradas = new ArrayList<>();

    @Column(name = "passageiros", nullable = false)
    private int passageiros;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false)
    private CategoriaViagem categoria;

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

    @Column(name = "valor_recebido")
    private BigDecimal valorRecebido;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusViagem status;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "viagem_id")
    private List<Documento> documentos = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "tb_viagem_motorista")
    private List<Motorista> motoristas = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "tb_viagem_veiculo")
    private List<Veiculo> veiculos = new ArrayList<>();
}