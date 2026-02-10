/**
 * @author falvesmac
 */

package br.com.falves.service.viagem;

import br.com.falves.dao.motorista.IMotoristaDAO;
import br.com.falves.dao.veiculo.IVeiculoDAO;
import br.com.falves.dao.veiculo.manutencao.IManutencaoDAO;
import br.com.falves.dao.viagem.IViagemDAO;
import br.com.falves.domain.motorista.Motorista;
import br.com.falves.domain.motorista.StatusMotorista;
import br.com.falves.domain.movimentacao.Movimentacao;
import br.com.falves.domain.movimentacao.StatusMovimentacao;
import br.com.falves.domain.movimentacao.TipoMovimentacao;
import br.com.falves.domain.veiculo.StatusVeiculo;
import br.com.falves.domain.veiculo.Veiculo;
import br.com.falves.domain.veiculo.manutencao.StatusManutencao;
import br.com.falves.domain.viagem.StatusViagem;
import br.com.falves.domain.viagem.Viagem;
import br.com.falves.service.movimentacao.MovimentacaoService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ViagemService {
    private final MovimentacaoService movimentacaoService;
    private final IViagemDAO viagemDAO;
    private final IMotoristaDAO motoristaDAO;
    private final IVeiculoDAO veiculoDAO;
    private final IManutencaoDAO manutencaoDAO;

    public ViagemService(MovimentacaoService movimentacaoService, IViagemDAO viagemDAO,
                        IMotoristaDAO motoristaDAO, IVeiculoDAO veiculoDAO,
                        IManutencaoDAO manutencaoDAO) {
        this.movimentacaoService = movimentacaoService;
        this.viagemDAO = viagemDAO;
        this.motoristaDAO = motoristaDAO;
        this.veiculoDAO = veiculoDAO;
        this.manutencaoDAO = manutencaoDAO;
    }

    private static Movimentacao getMovimentacao(Viagem viagem) {
        Movimentacao movimentacao = new Movimentacao();
        movimentacao.setTipo(TipoMovimentacao.ENTRADA);
        movimentacao.setData(viagem.getDataSaida());
        movimentacao.setDescricao("Valor da viagem agendada para retorno no dia " + viagem.getDataSaida());
        movimentacao.setViagem(viagem);
        movimentacao.setStatus(StatusMovimentacao.PENDENTE);
        movimentacao.setValor(viagem.getValorTotal());

        if (viagem.getValorRecebido() == viagem.getValorTotal()){
            movimentacao.setStatus(StatusMovimentacao.CONCLUIDA);
        }
        return movimentacao;
    }

    private Movimentacao encontraMovimentacaoDeEntrada(Viagem viagem) {
        return movimentacaoService.listarMovimentacoesPorViagem(viagem.getId()).stream()
                .filter(m -> m.getTipo() == TipoMovimentacao.ENTRADA)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Movimentação de entrada não encontrada para a viagem: " + viagem.getId()));
    }


    private LocalDateTime combinarDataEHorario(LocalDate data, String horario) {
        try {
            LocalTime tempo = LocalTime.parse(horario);
            return LocalDateTime.of(data, tempo);
        } catch (Exception e) {
            throw new IllegalArgumentException("Formato de horário inválido. Use HH:mm");
        }
    }

    public void verificarSeMotoristaEVeiculoPossuemViagensNaDataInformada(LocalDateTime saida, LocalDateTime retorno, Viagem viagem) {
        // VALIDAÇÕES DE VEICULO
        for (Veiculo veiculo : viagem.getVeiculos()) {
            Optional<Veiculo> veiculoOpt = veiculoDAO.buscarPorId(veiculo.getId());
            if (veiculoOpt.isEmpty()) {
                throw new IllegalArgumentException("Veículo com ID " + veiculo.getId() + " não encontrado");
            }

            if (veiculoOpt.get().getStatus().equals(StatusVeiculo.MANUTENCAO) || veiculo.getStatus().equals(StatusVeiculo.DESATIVADO)){
                throw new IllegalArgumentException("Veículo com ID " + veiculo.getId() + " não está disponível para a viagem");
            }

            manutencaoDAO.buscarPorVeiculo(veiculo.getId()).forEach(m -> {
                if (m.getStatus().equals(StatusManutencao.AGENDADA) && m.getData().isBefore(viagem.getDataRetorno()) && m.getData().isAfter(viagem.getDataSaida())){
                    throw new IllegalArgumentException("Veículo com ID " + veiculo.getId() + " está em manutenção durante o período da viagem");
                }
            });

            viagemDAO.buscarPorVeiculo(veiculo.getId()).forEach(v -> {
                LocalDateTime vSaida = combinarDataEHorario(v.getDataSaida(), v.getHorarioSaida());
                LocalDateTime vRetorno = combinarDataEHorario(v.getDataRetorno(), v.getHorarioRetorno());

                if (viagem.getId() != null && viagem.getId().equals(v.getId())) {
                    return;
                }

                if (saida.isBefore(vRetorno) && retorno.isAfter(vSaida)) {
                    throw new IllegalArgumentException("Conflito de agenda detectado!");
                }
            });
        }

        for (Motorista motorista : viagem.getMotoristas()){
            Optional<Motorista> motoristaOpt = motoristaDAO.buscarPorId(motorista.getId());
            if (motoristaOpt.isEmpty()) {
                throw new IllegalArgumentException("Motorista com ID " + motorista.getId() + " não encontrado");
            }

            if (motorista.getStatus().equals(StatusMotorista.EM_VIAGEM)){
                throw new IllegalArgumentException("Motorista com ID " + motorista.getId() + " não está disponível para a viagem");
            }

            if (motorista.getDocumentos().stream().anyMatch(doc -> doc.getDataVencimento().isBefore(viagem.getDataSaida()))){
                throw new IllegalArgumentException("Motorista com ID " + motorista.getId() + " possui documentos que já venceram antes da viagem");
            }

            if (motorista.getDocumentos().stream().anyMatch(doc -> doc.getDataVencimento().isBefore(viagem.getDataRetorno()))){
                throw new IllegalArgumentException("Motorista com ID " + motorista.getId() + " possui documentos que vencerão durante a viagem");
            }

            viagemDAO.buscarPorMotorista(motorista.getId()).forEach(v -> {
                LocalDateTime vSaida = combinarDataEHorario(v.getDataSaida(), v.getHorarioSaida());
                LocalDateTime vRetorno = combinarDataEHorario(v.getDataRetorno(), v.getHorarioRetorno());

                if (viagem.getId() != null && viagem.getId().equals(v.getId())) {
                    return;
                }

                if (saida.isBefore(vRetorno) && retorno.isAfter(vSaida)) {
                    throw new IllegalArgumentException("Conflito de agenda detectado!");
                }
            });
        }
    }

    public void agendarViagem(Viagem viagem) {
        if (viagem == null) {
            throw new IllegalArgumentException("Viagem não pode ser nula");
        }

        if (viagem.getVeiculos() == null || viagem.getVeiculos().isEmpty()) {
            throw new IllegalArgumentException("Viagem deve ter pelo menos um veículo associado");
        }

        if (viagem.getCategoria() == null) {
            throw new IllegalArgumentException("Categoria da viagem não pode ser nula");
        }

        if (viagem.getDataSaida() == null) {
            throw new IllegalArgumentException("Data de saída da viagem não pode ser nula");
        }

        if (viagem.getHorarioSaida() == null) {
            throw new IllegalArgumentException("Horário de saída da viagem não pode ser nulo");
        }

        if (viagem.getStatus() != null && viagem.getStatus() != StatusViagem.AGENDADA) {
            throw new IllegalArgumentException("Status inicial da viagem deve ser AGENDADA");
        }

        if (viagem.getDataSaida().isBefore(LocalDate.now())){
            throw new IllegalArgumentException("Data de saída da viagem não pode ser no passado");
        }

        if (viagem.getDataSaida().isAfter(viagem.getDataRetorno())){
            throw new IllegalArgumentException("Data de retorno da viagem não pode ser antes da data de saída");
        }

        LocalDateTime saida = combinarDataEHorario(viagem.getDataSaida(), viagem.getHorarioSaida());
        LocalDateTime retorno = combinarDataEHorario(viagem.getDataRetorno(), viagem.getHorarioRetorno());

        if (viagem.getDataSaida() == viagem.getDataRetorno()){
            if(saida.isAfter(retorno) || saida.isEqual(retorno)){
                throw new IllegalArgumentException("Horário de retorno da viagem não pode ser antes do horário de saída ou igual");
            }
        }

        if (viagem.getVeiculos().size() > viagem.getMotoristas().size()){
            throw new IllegalArgumentException("Número de motoristas insuficiente para o número de veículos na viagem");
        }

        verificarSeMotoristaEVeiculoPossuemViagensNaDataInformada(saida, retorno, viagem);

        // Movimentação de entrada para a viagem
        Movimentacao movimentacao = getMovimentacao(viagem);

        try {
            viagem.setStatus(StatusViagem.AGENDADA);
            viagemDAO.salvar(viagem);
            movimentacaoService.realizarMovimentacao(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao agendar viagem: " + e.getMessage());
        }
    }

    public void cancelarViagem(UUID viagemId) {
        Optional<Viagem> viagemOpt = viagemDAO.buscarPorId(viagemId);
        if (viagemOpt.isEmpty()) {
            throw new IllegalArgumentException("Viagem com ID " + viagemId + " não encontrada");
        }

        Viagem viagem = viagemOpt.get();

        if (viagem.getStatus() == StatusViagem.CANCELADA) {
            throw new IllegalArgumentException("Viagem com ID " + viagemId + " já está cancelada");
        }

        if (viagem.getStatus() == StatusViagem.CONCLUIDA) {
            throw new IllegalArgumentException("Viagem com ID " + viagemId + " já foi concluída e não pode ser cancelada");
        }

        Movimentacao movimentacao = encontraMovimentacaoDeEntrada(viagem);

        movimentacao.setStatus(StatusMovimentacao.CANCELADA);


        try {
            viagem.setStatus(StatusViagem.CANCELADA);
            viagemDAO.atualizar(viagem);
            movimentacaoService.editarMovimentacao(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao cancelar viagem: " + e.getMessage());
        }
    }

    public void editarViagem(Viagem viagem) {
        if (viagem == null) {
            throw new IllegalArgumentException("Viagem não pode ser nula");
        }

        if (viagem.getId() == null) {
            throw new IllegalArgumentException("ID da viagem não pode ser nulo para edição");
        }

        Optional<Viagem> viagemOpt = viagemDAO.buscarPorId(viagem.getId());
        if (viagemOpt.isEmpty()) {
            throw new IllegalArgumentException("Viagem com ID " + viagem.getId() + " não encontrada");
        }

        Viagem viagemExistente = viagemOpt.get();

        if (viagemExistente.getStatus() == StatusViagem.CANCELADA) {
            throw new IllegalArgumentException("Viagem com ID " + viagem.getId() + " está cancelada e não pode ser editada");
        }

        if (viagemExistente.getStatus() == StatusViagem.CONCLUIDA) {
            throw new IllegalArgumentException("Viagem com ID " + viagem.getId() + " já foi concluída e não pode ser editada");
        }

        LocalDateTime saida = combinarDataEHorario(viagem.getDataSaida(), viagem.getHorarioSaida());
        LocalDateTime retorno = combinarDataEHorario(viagem.getDataRetorno(), viagem.getHorarioRetorno());

        verificarSeMotoristaEVeiculoPossuemViagensNaDataInformada(saida, retorno, viagem);


        // Atualiza a movimentação de entrada associada à viagem caso o valor recebido tenha sido alterado
        Movimentacao movimentacao = encontraMovimentacaoDeEntrada(viagem);

        if (movimentacao.getStatus() == StatusMovimentacao.CONCLUIDA) {
            throw new IllegalArgumentException("Não é possível editar o valor de uma viagem com movimentação já concluída. Viagem ID: " + viagem.getId());
        }

        if (viagem.getValorRecebido() != viagem.getValorTotal()){
            movimentacao.setValor(viagem.getValorRecebido());
        } else {
            movimentacao.setValor(viagem.getValorTotal());
            movimentacao.setStatus(StatusMovimentacao.CONCLUIDA);
        }

        try {
            viagemDAO.atualizar(viagem);
            movimentacaoService.editarMovimentacao(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao editar viagem: " + e.getMessage());
        }
    }

    public Optional<Viagem> buscarViagemPorId(UUID id) {
        try {
            Optional<Viagem> viagemOpt = viagemDAO.buscarPorId(id);
            if (viagemOpt.isEmpty()) {
                throw new IllegalArgumentException("Viagem com ID " + id + " não encontrada");
            }
            return viagemOpt;
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar viagem: " + e.getMessage());
        }
    }

    public List<Viagem> listarViagens() {
        try {
            return viagemDAO.buscarTodos();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao listar viagens: " + e.getMessage());
        }
    }

    public void concluirViagem(UUID viagemId) {
        Optional<Viagem> viagemOpt = viagemDAO.buscarPorId(viagemId);
        if (viagemOpt.isEmpty()) {
            throw new IllegalArgumentException("Viagem com ID " + viagemId + " não encontrada");
        }

        Viagem viagem = viagemOpt.get();

        if (viagem.getStatus() != StatusViagem.AGENDADA) {
            throw new IllegalArgumentException("Viagem com ID " + viagemId + " não está agendada e não pode ser concluída");
        }

        // Atualiza a movimentação de entrada associada à viagem caso o valor recebido tenha sido alterado
        Movimentacao movimentacao = encontraMovimentacaoDeEntrada(viagem);

        if (viagem.getValorRecebido() != viagem.getValorTotal()){
            movimentacao.setValor(viagem.getValorRecebido());
        } else {
            movimentacao.setValor(viagem.getValorTotal());
            movimentacao.setStatus(StatusMovimentacao.CONCLUIDA);
        }

        try {
            viagem.setStatus(StatusViagem.CONCLUIDA);
            viagemDAO.atualizar(viagem);
            movimentacaoService.editarMovimentacao(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao concluir viagem: " + e.getMessage());
        }
    }
}