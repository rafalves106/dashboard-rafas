/**
 * @author falvesmac
 */

package br.com.falves.dao.cadastro;

import br.com.falves.domain.cadastro.Cadastro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;

public class CadastroDAO implements ICadastroDAO{
    private final EntityManagerFactory emf;

    public CadastroDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Boolean salvar(Cadastro entity) {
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
    public void atualizar(Cadastro entity) {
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
    public void deletar(Long id) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            Cadastro cadastro = em.find(Cadastro.class, id);
            if (cadastro != null) {
                em.remove(cadastro);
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
    public Optional<Cadastro> buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();

        try {
            Cadastro cadastro = em.find(Cadastro.class, id);
            return Optional.ofNullable(cadastro);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Cadastro> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT c FROM Cadastro c", Cadastro.class).getResultList();
        } finally {
            em.close();
        }
    }
}