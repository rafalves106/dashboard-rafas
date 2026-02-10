/**
 * @author falvesmac
 */

package br.com.falves.service.veiculo.manutencao;

import br.com.falves.dao.veiculo.IVeiculoDAO;
import br.com.falves.dao.veiculo.manutencao.IManutencaoDAO;
import br.com.falves.domain.movimentacao.CategoriaMovimentacao;
import br.com.falves.domain.movimentacao.Movimentacao;
import br.com.falves.domain.movimentacao.StatusMovimentacao;
import br.com.falves.domain.movimentacao.TipoMovimentacao;
import br.com.falves.domain.veiculo.Veiculo;
import br.com.falves.domain.veiculo.manutencao.Manutencao;
import br.com.falves.domain.veiculo.manutencao.StatusManutencao;
import br.com.falves.service.movimentacao.MovimentacaoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ManutencaoService {
    private final IManutencaoDAO manutencaoDAO;
    private final IVeiculoDAO veiculoDAO;
    private final MovimentacaoService movimentacaoService;

    public ManutencaoService(IManutencaoDAO manutencaoDAO, IVeiculoDAO veiculoDAO, MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
        this.manutencaoDAO = manutencaoDAO;
        this.veiculoDAO = veiculoDAO;
    }

    private void gerarFinanceiroAutomatico(Manutencao manutencao){
        Movimentacao custoManutencao = new Movimentacao();
        custoManutencao.setTipo(TipoMovimentacao.SAIDA);
        custoManutencao.setCategoria(CategoriaMovimentacao.MANUTENCAO);
        custoManutencao.setValor(manutencao.getCusto());
        custoManutencao.setDescricao("Manutenção Automática: " + manutencao.getTitulo());
        custoManutencao.setData(LocalDate.now());
        custoManutencao.setVeiculo(manutencao.getVeiculo());
        custoManutencao.setStatus(StatusMovimentacao.CONCLUIDA);

        movimentacaoService.realizarMovimentacao(custoManutencao);
    }


    public void registrarManutencao(Manutencao manutencao, Veiculo veiculo) {
        if (manutencao == null) {
            throw new IllegalArgumentException("Manutenção não pode ser nula");
        }

        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo");
        }

        if (manutencao.getStatus().equals(StatusManutencao.AGENDADA) && manutencao.getKmRealizada() > 0) {
            throw new IllegalArgumentException("Manutenção AGENDADA não pode ter km realizada maior que zero");
        }

        if (manutencao.getStatus().equals(StatusManutencao.AGENDADA) && manutencao.getKmAgendada() < veiculo.getKmAtual()) {
            throw new IllegalArgumentException("O km agendado para a manutenção não pode ser menor que a km atual do veículo");
        }

        if (manutencao.getStatus().equals(StatusManutencao.CONCLUIDA) && manutencao.getKmRealizada() <= 0) {
            throw new IllegalArgumentException("Manutenção CONCLUÍDA deve ter km realizada maior que zero");
        }

        if (manutencao.getStatus().equals(StatusManutencao.CONCLUIDA) && manutencao.getKmAgendada() > 0) {
            throw new IllegalArgumentException("Manutenção CONCLUÍDA não pode ter km agendada maior que zero");
        }

        if (manutencao.getData().isAfter(LocalDate.now()) && manutencao.getStatus().equals(StatusManutencao.CONCLUIDA)) {
            throw new IllegalArgumentException("Manutenção com data futura não pode ser CONCLUÍDA");
        }

        if (manutencao.getData().isBefore(LocalDate.now()) && manutencao.getStatus().equals(StatusManutencao.AGENDADA)) {
            throw new IllegalArgumentException("Manutenção com data passada não pode ser AGENDADA");
        }

        if (manutencao.getStatus().equals(StatusManutencao.CONCLUIDA)) {
            manutencaoDAO.buscarPorVeiculo(veiculo.getId()).stream()
                    .filter(m -> m.getStatus().equals(StatusManutencao.AGENDADA))
                    .filter(m -> m.getKmAgendada() < manutencao.getKmRealizada())
                    .forEach(m -> {
                        m.setStatus(StatusManutencao.CANCELADA);
                        manutencaoDAO.atualizar(m);
                    });
        }

        manutencao.setVeiculo(veiculo);

        try {
            Boolean salvo = manutencaoDAO.salvar(manutencao);
            if (salvo && manutencao.getStatus().equals(StatusManutencao.CONCLUIDA)) {
                gerarFinanceiroAutomatico(manutencao);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao registrar manutenção: " + e.getMessage());
        }
    }

    public void editarManutencao(Manutencao manutencao) {
        Optional<Manutencao> manutencaoOriginal = manutencaoDAO.buscarPorId(manutencao.getId());

        if (manutencao.getData() == null) {
            throw new IllegalArgumentException("Data da manutenção não pode ser nula");
        }

        if (manutencaoOriginal.isEmpty()) {
            throw new IllegalArgumentException("Manutenção com ID " + manutencao.getId() + " não encontrada");
        }

        if (manutencaoOriginal.get().getStatus() == StatusManutencao.AGENDADA &&
                manutencao.getStatus() == StatusManutencao.CONCLUIDA) {

            if (manutencao.getKmRealizada() < manutencaoOriginal.get().getVeiculo().getKmAtual()) {
                throw new IllegalArgumentException("KM realizada não pode ser menor que a atual do veículo.");
            }

            manutencaoDAO.buscarPorVeiculo(manutencaoOriginal.get().getVeiculo().getId()).stream()
                    .filter(m -> m.getStatus().equals(StatusManutencao.AGENDADA) && !m.getId().equals(manutencao.getId()))
                    .filter(m -> m.getKmAgendada() < manutencao.getKmRealizada())
                    .forEach(m -> {
                        m.setStatus(StatusManutencao.CANCELADA);
                        manutencaoDAO.atualizar(m);
                    });

            Veiculo v = manutencaoOriginal.get().getVeiculo();
            v.setKmAtual(manutencao.getKmRealizada());
            veiculoDAO.atualizar(v);
        }

        try {
            manutencaoDAO.atualizar(manutencao);
            if (!manutencaoOriginal.get().getStatus().equals(StatusManutencao.CONCLUIDA) && manutencao.getStatus().equals(StatusManutencao.CONCLUIDA)) {
                gerarFinanceiroAutomatico(manutencao);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao editar manutenção: " + e.getMessage());
        }
    }

    public Optional<Manutencao> buscarManutencaoPorId(UUID id){
        try {
            return manutencaoDAO.buscarPorId(id);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenção: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculo(veiculoId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesAgendadasPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculoEStatus(veiculoId, StatusManutencao.AGENDADA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções agendadas: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesConcluidasPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculoEStatus(veiculoId, StatusManutencao.CONCLUIDA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções concluídas: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesPendentesPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculoEStatus(veiculoId, StatusManutencao.PENDENTE);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções pendentes: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesEmAndamentoPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculoEStatus(veiculoId, StatusManutencao.EM_ANDAMENTO);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções em andamento: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesCanceladasPorVeiculo(UUID veiculoId){
        try {
            return manutencaoDAO.buscarPorVeiculoEStatus(veiculoId, StatusManutencao.CANCELADA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções canceladas: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesAgendadas(){
        try {
            return manutencaoDAO.buscarPorStatus(StatusManutencao.AGENDADA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções agendadas: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesConcluidas(){
        try {
            return manutencaoDAO.buscarPorStatus(StatusManutencao.CONCLUIDA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções concluídas: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesPendentes(){
        try {
            return manutencaoDAO.buscarPorStatus(StatusManutencao.PENDENTE);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções pendentes: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesEmAndamento(){
        try {
            return manutencaoDAO.buscarPorStatus(StatusManutencao.EM_ANDAMENTO);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções em andamento: " + e.getMessage());
        }
    }

    public List<Manutencao> buscarManutencoesCanceladas(){
        try {
            return manutencaoDAO.buscarPorStatus(StatusManutencao.CANCELADA);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar manutenções canceladas: " + e.getMessage());
        }
    }

    public List<Veiculo> buscarVeiculosComManutencaoProxima(){
        List<Manutencao> agendadas = buscarManutencoesAgendadas();

        return agendadas.stream()
                .filter(m -> (m.getKmAgendada()) - m.getVeiculo().getKmAtual() <= 1000)
                .map(Manutencao::getVeiculo)
                .distinct()
                .toList();
    }

    public List<Manutencao> listarManutencoes(){
        try {
            return manutencaoDAO.buscarTodos();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao listar manutenções: " + e.getMessage());
        }
    }
}