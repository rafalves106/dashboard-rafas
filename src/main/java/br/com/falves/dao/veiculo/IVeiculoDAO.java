package br.com.falves.dao.veiculo;

import br.com.falves.dao.IDAO;
import br.com.falves.domain.veiculo.StatusVeiculo;
import br.com.falves.domain.veiculo.Veiculo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IVeiculoDAO extends IDAO<Veiculo, UUID> {
    List<Veiculo> buscarPorStatus(StatusVeiculo status);

    Optional<Veiculo> buscarPorPlaca(String placa);
}
