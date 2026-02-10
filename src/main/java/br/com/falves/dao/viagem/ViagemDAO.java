/**
 * @author falvesmac
 */

package br.com.falves.dao.viagem;

import br.com.falves.domain.viagem.StatusViagem;
import br.com.falves.domain.viagem.Viagem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ViagemDAO implements IViagemDAO {
    private final EntityManagerFactory emf;

    public ViagemDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public List<Viagem> buscarPorMotorista(UUID motoristaId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.motorista.id = :motoristaId", Viagem.class)
                    .setParameter("motoristaId", motoristaId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorVeiculo(UUID veiculoId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.veiculo.id = :veiculoId", Viagem.class)
                    .setParameter("veiculoId", veiculoId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorDestino(String destino) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.destino = :destino", Viagem.class)
                    .setParameter("destino", destino)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorMotoristaEVeiculo(UUID motoristaId, UUID veiculoId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.motorista.id = :motoristaId AND v.veiculo.id = :veiculoId", Viagem.class)
                    .setParameter("motoristaId", motoristaId)
                    .setParameter("veiculoId", veiculoId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorStatus(StatusViagem statusViagem) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.status = :statusViagem", Viagem.class)
                    .setParameter("statusViagem", statusViagem)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarEntreDatas(LocalDate dataInicio, LocalDate dataFim) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.dataSaida BETWEEN :dataInicio AND :dataFim", Viagem.class)
                    .setParameter("dataInicio", dataInicio)
                    .setParameter("dataFim", dataFim)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorDataDeSaida(LocalDate dataSaida) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.dataSaida = :dataSaida", Viagem.class)
                    .setParameter("dataSaida", dataSaida)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarPorDataDeRetorno(LocalDate dataRetorno) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v WHERE v.dataRetorno = :dataRetorno", Viagem.class)
                    .setParameter("dataRetorno", dataRetorno)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Boolean salvar(Viagem entity) {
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
    public void atualizar(Viagem entity) {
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
            Viagem viagem = em.find(Viagem.class, id);
            if (viagem != null) {
                em.remove(viagem);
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
    public Optional<Viagem> buscarPorId(UUID id) {
        EntityManager em = emf.createEntityManager();

        try {
            Viagem viagem = em.find(Viagem.class, id);
            return Optional.ofNullable(viagem);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Viagem> buscarTodos() {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery("SELECT v FROM Viagem v", Viagem.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}