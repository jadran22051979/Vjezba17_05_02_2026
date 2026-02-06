package org.example;

import org.example.model.Product;
import org.example.util.TransactionIsolationLevel;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        for (TransactionIsolationLevel level : TransactionIsolationLevel.values()) {
            testIsolationLevel(level);
        }

        HibernateUtil.shutdown();
    }

    private static void testIsolationLevel(TransactionIsolationLevel isolationLevel) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        session.doWork(connection -> {
            try {
                connection.setTransactionIsolation(isolationLevel.getLevel());
                System.out.println("Testiranje Isolation Levela: " + isolationLevel);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        Transaction tx = session.beginTransaction();

        try {
            System.out.println("Waiting before update...");
            Thread.sleep(5000);

            Product product = session.get(Product.class, 1L);

            if (product == null) {
                System.out.println("Product ne postoji, kreiram novi...");

                product = new Product("test-user", BigDecimal.valueOf(100));
                session.persist(product);

                // flush da dobijemo ID
                session.flush();
            }

            System.out.println("Promjena stanja Entitya ");
            product.setPrice(product.getPrice().add(BigDecimal.TEN));

            System.out.println("Entity promijenjen..");


            System.out.println("Flush sesije...");
            session.flush();

            System.out.println("Commit transakcije...");
            tx.commit();

        } catch (Exception e) {
            tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }


}