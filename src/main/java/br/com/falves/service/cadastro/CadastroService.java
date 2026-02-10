/**
 * @author falvesmac
 */

package br.com.falves.service.cadastro;

import br.com.falves.dao.cadastro.ICadastroDAO;
import br.com.falves.domain.cadastro.Cadastro;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CadastroService {
    private final ICadastroDAO cadastroDAO;

    public CadastroService(ICadastroDAO cadastroDAO) {
        this.cadastroDAO = cadastroDAO;
    }

    public void salvarCadastro(Cadastro cadastro) {
        if (cadastro == null) {
            throw new IllegalArgumentException("Cadastro nulo não pode ser salvo.");
        }

        if (cadastro.getNome() == null || cadastro.getNome().isEmpty()) {
            throw new IllegalArgumentException("Nome do cadastro é obrigatório.");
        }

        if (cadastro.getDataCadastro() == null) {
            throw new IllegalArgumentException("Data de cadastro é obrigatória.");
        }

        if (cadastro.getDataCadastro().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de cadastro não pode ser futura.");
        }

        if (cadastro.getStatus() == null) {
            throw new IllegalArgumentException("Status do cadastro é obrigatório.");
        }

        try {
            cadastroDAO.salvar(cadastro);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar o cadastro: " + e.getMessage(), e);
        }
    }

    public void editarCadastro(Cadastro cadastroAtualizado) {
        if (cadastroAtualizado == null || cadastroAtualizado.getId() == null) {
            throw new IllegalArgumentException("Cadastro ou ID do cadastro nulo não pode ser atualizado.");
        }

        Optional<Cadastro> cadastroAntigo = cadastroDAO.buscarPorId(cadastroAtualizado.getId());

        if (cadastroAntigo.isEmpty()) {
            throw new IllegalArgumentException("Cadastro com ID " + cadastroAtualizado.getId() + " não encontrado.");
        }

        cadastroAtualizado.setId(cadastroAntigo.get().getId());
        cadastroAtualizado.setDataCadastro(cadastroAntigo.get().getDataCadastro());
        cadastroAtualizado.setDataAtualizacao(LocalDate.now());

        try {
            cadastroDAO.atualizar(cadastroAtualizado);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar o cadastro: " + e.getMessage(), e);
        }
    }

    public Optional<Cadastro> buscarCadastroPorId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID do cadastro nulo não pode ser buscado.");
        }

        try {
            return cadastroDAO.buscarPorId(id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar o cadastro: " + e.getMessage(), e);
        }
    }

    public void deletarCadastro(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID do cadastro nulo não pode ser deletado.");
        }

        try {
            cadastroDAO.deletar(id);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar o cadastro: " + e.getMessage(), e);
        }
    }

    public List<Cadastro> listarTodosCadastros() {
        try {
            return cadastroDAO.buscarTodos();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar os cadastros: " + e.getMessage(), e);
        }
    }
}