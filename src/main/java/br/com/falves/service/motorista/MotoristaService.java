/**
 * @author falvesmac
 */

package br.com.falves.service.motorista;

import br.com.falves.dao.motorista.IMotoristaDAO;
import br.com.falves.dao.viagem.IViagemDAO;
import br.com.falves.domain.motorista.Motorista;
import br.com.falves.domain.motorista.StatusMotorista;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MotoristaService {
    private final IMotoristaDAO motoristaDAO;
    private final IViagemDAO viagemDAO;

    public MotoristaService(IMotoristaDAO motoristaDAO, IViagemDAO viagemDAO) {
        this.viagemDAO = viagemDAO;
        this.motoristaDAO = motoristaDAO;
    }

    public void salvarMotorista(Motorista motorista){
        if (motorista == null) {
            throw new IllegalArgumentException("Motorista não pode ser nulo");
        }

        if (motorista.getNome() == null || motorista.getNome().isEmpty()) {
            throw new IllegalArgumentException("Nome do motorista é obrigatório");
        }

        if (motorista.getTelefone() == null || motorista.getTelefone().isEmpty()) {
            throw new IllegalArgumentException("Telefone do motorista é obrigatório");
        }

        motorista.setStatus(StatusMotorista.AGUARDANDO);
        motorista.setCadastros(new ArrayList<>());
        motorista.setDocumentos(new ArrayList<>());

        try {
            motoristaDAO.salvar(motorista);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar motorista: " + e.getMessage(), e);
        }
    }

    public void editarMotorista(Motorista motoristaAtualizado) {
        if (motoristaAtualizado == null || motoristaAtualizado.getId() == null) {
            throw new IllegalArgumentException("Motorista ou ID do motorista nulo não pode ser atualizado.");
        }

        Motorista motoristaAntigo = motoristaDAO.buscarPorId(motoristaAtualizado.getId())
                .orElseThrow(() -> new IllegalArgumentException("Motorista com ID " + motoristaAtualizado.getId() + " não encontrado."));

        motoristaAtualizado.setId(motoristaAntigo.getId());
        motoristaAtualizado.setCadastros(motoristaAntigo.getCadastros());
        motoristaAtualizado.setDocumentos(motoristaAntigo.getDocumentos());

        try {
            motoristaDAO.atualizar(motoristaAtualizado);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar o motorista: " + e.getMessage(), e);
        }
    }

    public void deletarMotorista(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID do motorista nulo não pode ser deletado.");
        }

        viagemDAO.buscarPorMotorista(id).forEach(v -> {
            if (v.getDataSaida().isBefore(LocalDate.now()) && v.getDataRetorno().isAfter(LocalDate.now())){
                throw new IllegalArgumentException("Motorista com ID " + id + " está em uma viagem ativa e não pode ser deletado.");
            }

            if (v.getDataSaida().isAfter(LocalDate.now())){
                throw new IllegalArgumentException("Motorista com ID " + id + " possui viagens futuras e não pode ser deletado.");
            }
        });

        try {
            motoristaDAO.deletar(id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar o motorista: " + e.getMessage(), e);
        }
    }

    public Optional<Motorista> buscarMotoristaPorId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID do motorista nulo não pode ser buscado.");
        }

        try {
            return motoristaDAO.buscarPorId(id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar o motorista: " + e.getMessage(), e);
        }
    }

    public List<Motorista> listarTodosMotoristas() {
        try {
            return motoristaDAO.buscarTodos();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar os motoristas: " + e.getMessage(), e);
        }
    }
}