package br.com.falves.dao;

import java.util.List;
import java.util.Optional;

public interface IDAO<T, K> {

    Boolean salvar(T entity);

    void atualizar(T entity);

    void deletar(K id);

    Optional<T> buscarPorId(K id);

    List<T> buscarTodos();
}
