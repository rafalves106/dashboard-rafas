/**
 * @author falvesmac
 */

package br.com.falves.service.movimentacao;

import br.com.falves.dao.movimentacao.IMovimentacaoDAO;
import br.com.falves.domain.movimentacao.Movimentacao;
import br.com.falves.domain.movimentacao.StatusMovimentacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MovimentacaoService {
    private final IMovimentacaoDAO movimentacaoDAO;

    public MovimentacaoService(IMovimentacaoDAO movimentacaoDAO) {
        this.movimentacaoDAO = movimentacaoDAO;
    }

    public void realizarMovimentacao(Movimentacao movimentacao) {

        if (movimentacao == null) {
            throw new IllegalArgumentException("Movimentação não pode ser nula");
        }

        if (movimentacao.getTipo() == null) {
            throw new IllegalArgumentException("Tipo da movimentação não pode ser nulo");
        }

        if (movimentacao.getStatus() == null) {
            throw new IllegalArgumentException("Status da movimentação não pode ser nulo");
        }

        if (movimentacao.getData() == null) {
            throw new IllegalArgumentException("Data da movimentação não pode ser nula");
        }

        if (movimentacao.getDescricao() == null || movimentacao.getDescricao().trim().isEmpty()) {
            throw new IllegalArgumentException("Descrição da movimentação não pode ser nula ou vazia");
        }

        if (movimentacao.getMotorista() == null && movimentacao.getVeiculo() == null) {
            throw new IllegalArgumentException("Movimentação deve estar associada a um motorista ou veículo");
        }

        if (movimentacao.getData().isAfter(LocalDate.now()) && movimentacao.getStatus().equals(StatusMovimentacao.CONCLUIDA)){
            throw new IllegalArgumentException("Movimentação com data futura não pode ser CONCLUÍDA");
        }

        if (movimentacao.getData().isBefore(LocalDate.now()) && movimentacao.getStatus().equals(StatusMovimentacao.PENDENTE)){
            throw new IllegalArgumentException("Movimentação com data passada não pode ser PENDENTE");
        }

        if (movimentacao.getValor().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Valor da movimentação não pode ser negativo ou zero");
        }

        if (movimentacao.getTipo() != movimentacao.getCategoria().getTipoEsperado()) {
            throw new IllegalArgumentException("Categoria da movimentação não é compatível com o tipo");
        }

        try {
            movimentacaoDAO.salvar(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao cadastrar movimentação: " + e.getMessage());
        }
    }

    public void editarMovimentacao(Movimentacao movimentacao) {
        Optional<Movimentacao> movimentacaoAntiga = movimentacaoDAO.buscarPorId(movimentacao.getId());
        if (movimentacaoAntiga.isEmpty()) {
            throw new IllegalArgumentException("Movimentação com ID " + movimentacao.getId() + " não encontrada");
        }
        try {
            movimentacaoDAO.atualizar(movimentacao);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao editar movimentação: " + e.getMessage());
        }
    }

    public void excluirMovimentacao(UUID id) {
        Optional<Movimentacao> movimentacao = movimentacaoDAO.buscarPorId(id);

        if (movimentacao.isEmpty()) {
            throw new IllegalArgumentException("Movimentação com ID " + id + " não encontrada");
        }

        try {
            movimentacaoDAO.deletar(movimentacao.get().getId());
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao excluir movimentação: " + e.getMessage());
        }
    }

    public Optional<Movimentacao> buscarMovimentacaoPorId(UUID id) {
        try {
            return movimentacaoDAO.buscarPorId(id);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar movimentação: " + e.getMessage());
        }
    }

    public List<Movimentacao> listarMovimentacoes() {
        try {
            return movimentacaoDAO.buscarTodos();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao listar movimentações: " + e.getMessage());
        }
    }

    public List<Movimentacao> listarMovimentacoesPorViagem(UUID viagemId) {
        try {
            return movimentacaoDAO.buscarPorViagem(viagemId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao listar movimentações por viagem: " + e.getMessage());
        }
    }
}