/**
 * @author falvesmac
 */

package br.com.falves.service.documento;

import br.com.falves.domain.documento.Documento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Optional;

public class DocumentoDAO implements IDocumentoDAO {
    private final EntityManagerFactory emf;

    public DocumentoDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Boolean salvar(Documento entity) {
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
    public void atualizar(Documento entity) {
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
            Documento documento = em.find(Documento.class, id);
            if (documento != null) {
                em.remove(documento);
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
    public Optional<Documento> buscarPorId(Long id) {
        EntityManager em = emf.createEntityManager();

        try {
            Documento documento = em.find(Documento.class, id);
            return Optional.ofNullable(documento);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Documento> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT d FROM Documento d", Documento.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}