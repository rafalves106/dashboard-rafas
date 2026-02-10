/**
 * @author falvesmac
 */

package br.com.falves.service.veiculo;

import br.com.falves.dao.veiculo.IVeiculoDAO;
import br.com.falves.dao.veiculo.manutencao.IManutencaoDAO;
import br.com.falves.dao.viagem.IViagemDAO;
import br.com.falves.domain.veiculo.Veiculo;
import br.com.falves.domain.viagem.StatusViagem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class VeiculoService {
    private final IVeiculoDAO veiculoDAO;
    private final IManutencaoDAO manutencaoDAO;
    private final IViagemDAO viagemDAO;

    public VeiculoService(IVeiculoDAO veiculoDAO, IManutencaoDAO manutencaoDAO, IViagemDAO viagemDAO) {
        this.manutencaoDAO = manutencaoDAO;
        this.viagemDAO = viagemDAO;
        this.veiculoDAO = veiculoDAO;
    }

    public void cadastrarVeiculo(Veiculo veiculo) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo");
        }

        if (veiculo.getKmAtual() < 0) {
            throw new IllegalArgumentException("Quilometragem atual do veículo não pode ser negativa");
        }


        if (veiculo.getPlaca() == null || veiculo.getPlaca().trim().isEmpty()) {
            throw new IllegalArgumentException("Placa do veículo não pode ser nula ou vazia");
        }

        if (veiculo.getModelo() == null || veiculo.getModelo().trim().isEmpty()) {
            throw new IllegalArgumentException("Modelo do veículo não pode ser nulo ou vazio");
        }

        if (veiculo.getAno() <= 0) {
            throw new IllegalArgumentException("Ano do veículo deve ser um valor positivo");
        }

        veiculoDAO.buscarPorPlaca(veiculo.getPlaca()).ifPresent(v -> {;
            throw new IllegalArgumentException("Já existe um veículo cadastrado com a placa: " + veiculo.getPlaca());
        });

        try {
            veiculoDAO.salvar(veiculo);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao cadastrar veículo: " + e.getMessage());
        }
    }

    public void editarVeiculo(Veiculo veiculo){
        Optional<Veiculo> veiculoOriginal = veiculoDAO.buscarPorId(veiculo.getId());

        if (veiculoOriginal.isEmpty()){
            throw new IllegalArgumentException("Veículo com ID " + veiculo.getId() + " não encontrado");
        }

        if (veiculoOriginal.get().getKmAtual() > veiculo.getKmAtual()) {
            throw new IllegalArgumentException("A quilometragem atual do veículo não pode ser menor que a anterior");
        }

        if (veiculo.getPlaca() == null || veiculo.getPlaca().trim().isEmpty()) {
            throw new IllegalArgumentException("Placa do veículo não pode ser nula ou vazia");
        }

        if (veiculo.getModelo() == null || veiculo.getModelo().trim().isEmpty()) {
            throw new IllegalArgumentException("Modelo do veículo não pode ser nulo ou vazio");
        }

        if (veiculo.getAno() <= 0) {
            throw new IllegalArgumentException("Ano do veículo deve ser um valor positivo");
        }

        try {
            veiculoDAO.atualizar(veiculo);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao editar veículo: " + e.getMessage());
        }
    }

    public void excluirVeiculo(Veiculo veiculo){
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo");
        }

        if (veiculo.getId() == null) {
            throw new IllegalArgumentException("ID do veículo não pode ser nulo para exclusão");
        }

        try {
            veiculoDAO.deletar(veiculo.getId());
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao excluir veículo: " + e.getMessage());
        }
    }

    public void deletarVeiculo(UUID id){
        Optional<Veiculo> veiculo = veiculoDAO.buscarPorId(id);

        if (veiculo.isEmpty()) {
            throw new IllegalArgumentException("Veículo com ID " + id + " não encontrado");
        }

        viagemDAO.buscarPorVeiculo(id).forEach(v -> {
            if (v.getStatus() != StatusViagem.CONCLUIDA &&  v.getStatus() != StatusViagem.CANCELADA){
                throw new IllegalArgumentException("Não é possível excluir veículo com viagens ativas ou agendadas. Viagem ID: " + v.getId());
            }
        });

        manutencaoDAO.buscarPorVeiculo(id).forEach(m -> {
            if (m.getStatus() != br.com.falves.domain.veiculo.manutencao.StatusManutencao.CONCLUIDA){
                throw new IllegalArgumentException("Não é possível excluir veículo com manutenções ativas ou agendadas. Manutenção ID: " + m.getId());
            }
        });

        try {
            veiculoDAO.deletar(veiculo.get().getId());
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao excluir veículo: " + e.getMessage());
        }
    }

    public Optional<Veiculo> buscarVeiculoPorId(UUID id){
        try {
            return veiculoDAO.buscarPorId(id);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao buscar veículo: " + e.getMessage());
        }
    }

    public List<Veiculo> listarVeiculos(){
        try {
            return veiculoDAO.buscarTodos();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erro ao listar veículos: " + e.getMessage());
        }
    }
}