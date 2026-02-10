/**
 * @author falvesmac
 */

package br.com.falves.dao.movimentacao;

import br.com.falves.domain.movimentacao.Movimentacao;
import br.com.falves.domain.movimentacao.TipoMovimentacao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MovimentacaoDAO implements IMovimentacaoDAO {
    private final EntityManagerFactory emf;

    public MovimentacaoDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Movimentacao> buscarPorVeiculo(UUID veiculoId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.veiculo.id = :veiculoId", Movimentacao.class)
                    .setParameter("veiculoId", veiculoId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarPorMotorista(UUID motoristaId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.motorista.id = :motoristaId", Movimentacao.class)
                    .setParameter("motoristaId", motoristaId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.data BETWEEN :dataInicio AND :dataFim", Movimentacao.class)
                    .setParameter("dataInicio", dataInicio)
                    .setParameter("dataFim", dataFim)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarPorTipo(TipoMovimentacao tipoMovimentacao) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.tipo = :tipoMovimentacao", Movimentacao.class)
                    .setParameter("tipoMovimentacao", tipoMovimentacao)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarPorVeiculoEMotorista(UUID veiculoId, UUID motoristaId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.veiculo.id = :veiculoId AND m.motorista.id = :motoristaId", Movimentacao.class)
                    .setParameter("veiculoId", veiculoId)
                    .setParameter("motoristaId", motoristaId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Boolean salvar(Movimentacao entity) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void atualizar(Movimentacao entity) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.merge(entity);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }

    @Override
    public void deletar(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            Movimentacao movimentacao = em.find(Movimentacao.class, id);
            if (movimentacao != null) {
                em.remove(movimentacao);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Movimentacao> buscarPorId(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            Movimentacao movimentacao = em.find(Movimentacao.class, id);
            return Optional.ofNullable(movimentacao);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m", Movimentacao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Movimentacao> buscarPorViagem(UUID viagemId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Movimentacao m WHERE m.viagem.id = :viagemId", Movimentacao.class)
                    .setParameter("viagemId", viagemId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}