/**
 * @author falvesmac
 */

package br.com.falves.domain.veiculo;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "tb_log_quilometragem")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LogQuilometragem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private int quilometragem;
}