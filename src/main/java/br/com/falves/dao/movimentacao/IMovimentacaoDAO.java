package br.com.falves.dao.movimentacao;

import br.com.falves.dao.IDAO;
import br.com.falves.domain.movimentacao.Movimentacao;
import br.com.falves.domain.movimentacao.TipoMovimentacao;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IMovimentacaoDAO extends IDAO<Movimentacao, UUID> {
    List<Movimentacao> buscarPorVeiculo(UUID veiculoId);

    List<Movimentacao> buscarPorMotorista(UUID motoristaId);

    List<Movimentacao> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim);

    List<Movimentacao> buscarPorTipo(TipoMovimentacao tipoMovimentacao);

    List<Movimentacao> buscarPorVeiculoEMotorista(UUID veiculoId, UUID motoristaId);

    List<Movimentacao> buscarPorViagem(UUID viagemId);
}
