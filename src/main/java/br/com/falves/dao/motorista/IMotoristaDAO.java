package br.com.falves.dao.motorista;

import br.com.falves.dao.IDAO;
import br.com.falves.domain.motorista.Motorista;
import br.com.falves.domain.motorista.StatusMotorista;

import java.util.List;
import java.util.UUID;

public interface IMotoristaDAO extends IDAO<Motorista, UUID> {
    List<Motorista> buscarPorStatus(StatusMotorista status);
}
