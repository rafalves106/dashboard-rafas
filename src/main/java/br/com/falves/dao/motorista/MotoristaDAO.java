/**
 * @author falvesmac
 */

package br.com.falves.dao.motorista;

import br.com.falves.domain.motorista.Motorista;
import br.com.falves.domain.motorista.StatusMotorista;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MotoristaDAO implements IMotoristaDAO{

    private final EntityManagerFactory emf;

    public MotoristaDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Motorista> buscarPorStatus(StatusMotorista status) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Motorista m WHERE m.status = :status", Motorista.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Boolean salvar(Motorista entity) {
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
    public void atualizar(Motorista entity) {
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
            Motorista motorista = em.find(Motorista.class, id);
            if (motorista != null) {
                em.remove(motorista);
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
    public Optional<Motorista> buscarPorId(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            Motorista motorista = em.find(Motorista.class, id);
            return Optional.ofNullable(motorista);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Motorista> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT m FROM Motorista m", Motorista.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}