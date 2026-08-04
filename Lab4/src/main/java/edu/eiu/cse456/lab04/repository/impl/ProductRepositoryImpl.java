package edu.eiu.cse456.lab04.repository.impl;

import edu.eiu.cse456.lab04.entity.Product;
import edu.eiu.cse456.lab04.repository.ProductRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private final SessionFactory sessionFactory;

    public ProductRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Product save(Product product) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                if (product.getId() == null) {
                    session.persist(product);
                } else {
                    session.merge(product);
                }
                tx.commit();
                return product;
            } catch (RuntimeException ex) {
                tx.rollback();
                throw ex;
            }
        }
    }

    @Override
    public Optional<Product> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(Product.class, id));
        }
    }
}
