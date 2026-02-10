/**
 * @author falvesmac
 */

package br.com.falves.dao.veiculo.manutencao;

import br.com.falves.domain.veiculo.manutencao.CategoriaManutencao;
import br.com.falves.domain.veiculo.manutencao.Manutencao;
import br.com.falves.domain.veiculo.manutencao.StatusManutencao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ManutencaoDAO implements IManutencaoDAO{
    private final EntityManagerFactory emf;

    public ManutencaoDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Manutencao> buscarPorVeiculo(UUID veiculoId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.veiculo.id = :veiculoId", Manutencao.class)
                    .setParameter("veiculoId", veiculoId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarPorStatus(StatusManutencao status) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.status = :status", Manutencao.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarPorVeiculoEStatus(UUID veiculoId, StatusManutencao status) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.veiculo.id = :veiculoId AND m.status = :status", Manutencao.class)
                    .setParameter("veiculoId", veiculoId)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarPorCategoria(CategoriaManutencao categoriaManutencao) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.categoria = :categoria", Manutencao.class)
                    .setParameter("categoria", categoriaManutencao)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarPorVeiculoECategoria(UUID veiculoId, CategoriaManutencao categoriaManutencao) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.veiculo.id = :veiculoId AND m.categoria = :categoria", Manutencao.class)
                    .setParameter("veiculoId", veiculoId)
                    .setParameter("categoria", categoriaManutencao)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarPorVeiculoStatusECategoria(UUID veiculoId, StatusManutencao status, CategoriaManutencao categoria) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m WHERE m.veiculo.id = :veiculoId AND m.status = :status AND m.categoria = :categoria", Manutencao.class)
                    .setParameter("veiculoId", veiculoId)
                    .setParameter("status", status)
                    .setParameter("categoria", categoria)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Boolean salvar(Manutencao entity) {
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
    public void atualizar(Manutencao entity) {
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
            Manutencao manutencao = em.find(Manutencao.class, id);
            if (manutencao != null) {
                em.remove(manutencao);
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
    public Optional<Manutencao> buscarPorId(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            Manutencao manutencao = em.find(Manutencao.class, id);
            return Optional.ofNullable(manutencao);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Manutencao> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Manutencao m", Manutencao.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}