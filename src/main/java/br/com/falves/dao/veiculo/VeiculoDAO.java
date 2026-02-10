/**
 * @author falvesmac
 */

package br.com.falves.dao.veiculo;

import br.com.falves.domain.veiculo.StatusVeiculo;
import br.com.falves.domain.veiculo.Veiculo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class VeiculoDAO implements IVeiculoDAO{
    private final EntityManagerFactory emf;

    public VeiculoDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Veiculo> buscarPorStatus(StatusVeiculo status) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Veiculo v WHERE v.status = :status", Veiculo.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Boolean salvar(Veiculo entity) {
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
    public void atualizar(Veiculo entity) {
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
            Veiculo veiculo = em.find(Veiculo.class, id);
            if (veiculo != null) {
                em.remove(veiculo);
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
    public Optional<Veiculo> buscarPorId(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            Veiculo veiculo = em.find(Veiculo.class, id);
            return Optional.ofNullable(veiculo);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Veiculo> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Veiculo v", Veiculo.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Veiculo> buscarPorPlaca(String placa) {
        EntityManager em = emf.createEntityManager();

        try {
            Veiculo veiculo = em.createQuery("SELECT v FROM Veiculo v WHERE v.placa = :placa", Veiculo.class)
                    .setParameter("placa", placa)
                    .getSingleResult();
            return Optional.ofNullable(veiculo);
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }
}