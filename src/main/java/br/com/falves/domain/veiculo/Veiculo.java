/**
 * @author falvesmac
 */

package br.com.falves.domain.veiculo;

import br.com.falves.domain.veiculo.manutencao.Manutencao;
import jakarta.persistence.*;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "tb_veiculo")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Veiculo {

    @Id
    private UUID id;

    @Column(nullable = false)
    @Description("Marca do veículo, não pode ser nulo")
    private String marca;

    @Column(nullable = false)
    @Description("Modelo do veículo, não pode ser nulo")
    private String modelo;

    @Column(nullable = false)
    @Description("Ano do veículo, não pode ser nulo")
    private int ano;

    @Column(nullable = false)
    @Description("Placa do veículo, não pode ser nulo")
    private String placa;

    @Column(nullable = false)
    @Description("Chassi do veículo, não pode ser nulo")
    private String chassi;

    @Column(nullable = false)
    @Description("Capacidade de passageiros do veículo, não pode ser nulo")
    private int capacidadePassageiros;

    @Column(nullable = false)
    @Description("Quilometragem atual do veículo, não pode ser nulo")
    private int kmAtual;

    @Column(nullable = false)
    @Description("Status atual do veículo, não pode ser nulo")
    @Enumerated(EnumType.STRING)
    private StatusVeiculo status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "veiculo_id")
    private Set<LogQuilometragem> logsQuilometragem;

    @OneToMany(mappedBy = "veiculo")
    private Set<Manutencao> manutencoes;
}