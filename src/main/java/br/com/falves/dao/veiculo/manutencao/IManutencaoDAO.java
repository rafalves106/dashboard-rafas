package br.com.falves.dao.veiculo.manutencao;

import br.com.falves.dao.IDAO;
import br.com.falves.domain.veiculo.manutencao.CategoriaManutencao;
import br.com.falves.domain.veiculo.manutencao.Manutencao;
import br.com.falves.domain.veiculo.manutencao.StatusManutencao;

import java.util.List;
import java.util.UUID;

public interface IManutencaoDAO extends IDAO<Manutencao, UUID> {
    List<Manutencao> buscarPorVeiculo(UUID veiculoId);

    List<Manutencao> buscarPorStatus(StatusManutencao status);

    List<Manutencao> buscarPorVeiculoEStatus(UUID veiculoId, StatusManutencao status);

    List<Manutencao> buscarPorCategoria(CategoriaManutencao categoriaManutencao);

    List<Manutencao> buscarPorVeiculoECategoria(UUID veiculoId, CategoriaManutencao categoriaManutencao);

    List<Manutencao> buscarPorVeiculoStatusECategoria(UUID veiculoId, StatusManutencao status, CategoriaManutencao categoria);
}
