package repositories.base;

import entities.BaseEntity;

import java.util.List;

public interface CrudRepository {

    BaseEntity save(BaseEntity entity);

    BaseEntity findById(Integer id);

    List<BaseEntity> findAll();

    void deleteById(Integer id);

    long count();

    boolean existsById(Integer id);
}
