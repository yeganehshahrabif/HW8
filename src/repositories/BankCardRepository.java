package repositories;

import entities.BankCard;
import repositories.base.CrudRepository;

public interface BankCardRepository extends CrudRepository {

    BankCard findByCardNumber(String cardNumber);

}
