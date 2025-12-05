package repositories;

import entities.User;
import repositories.base.CrudRepository;

public interface UserRepository extends CrudRepository {

    User findByUsername(String username);

}
