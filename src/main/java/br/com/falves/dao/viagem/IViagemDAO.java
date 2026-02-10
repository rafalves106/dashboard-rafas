package br.com.falves.dao.viagem;

import br.com.falves.dao.IDAO;
import br.com.falves.domain.viagem.StatusViagem;
import br.com.falves.domain.viagem.Viagem;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IViagemDAO extends IDAO<Viagem, UUID> {
    List<Viagem> buscarPorMotorista(UUID motoristaId);

    List<Viagem> buscarPorVeiculo(UUID veiculoId);

    List<Viagem> buscarPorDestino(String destino);

    List<Viagem> buscarPorMotoristaEVeiculo(UUID motoristaId, UUID veiculoId);

    List<Viagem> buscarPorStatus(StatusViagem statusViagem);

    List<Viagem> buscarEntreDatas(LocalDate dataInicio, LocalDate dataFim);

    List<Viagem> buscarPorDataDeSaida(LocalDate dataSaida);

    List<Viagem> buscarPorDataDeRetorno(LocalDate dataRetorno);
}
