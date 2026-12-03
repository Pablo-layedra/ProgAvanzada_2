package ec.edu.uce.pa.grupo.u2.pedido.infraestructure.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ec.edu.uce.pa.grupo.u2.pedido.domain.model.Pedido;
import ec.edu.uce.pa.grupo.u2.pedido.domain.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@ApplicationScoped
public class PedidoRepositoryImpl implements PedidoRepository {

    @Inject
    private EntityManager entityManager;

    @Override
    public void create(Pedido pedido) {
        this.entityManager.persist(pedido);
    }

    @Override
    public Optional<Pedido> read(Integer id) {
        Pedido pedido = this.entityManager.find(Pedido.class, id);
        return Optional.ofNullable(pedido);
    }

    // READ - NATIVE QUERY
    @Override
    public Optional<Pedido> readByNumberNative(String numero) {
        Query myQuery = this.entityManager.createNativeQuery(
                "SELECT * FROM pedidos p WHERE p.pedd_numero = :numero", Pedido.class);

        myQuery.setParameter("numero", numero);
        Pedido pedido = (Pedido) myQuery.getSingleResultOrNull();
        return Optional.ofNullable(pedido);
    }

    @Override
    public List<Pedido> readAllNative() {
        Query myQuery = this.entityManager.createNativeQuery(
                "SELECT * FROM pedidos", Pedido.class);

        return (List<Pedido>) myQuery.getResultList();
    }

    @Override
    public Optional<Pedido> readByNumber(String numero) {
        TypedQuery<Pedido> query = this.entityManager
                .createQuery("SELECT p FROM Pedido p WHERE p.numero = :numeroVariable", Pedido.class);
        query.setParameter("numeroVariable", numero);
        Pedido pedido = null;
        if (!query.getResultList().isEmpty()) {
            pedido = query.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    @Override
    public List<Pedido> readAll(Integer id) {
        return null;
    }

    // READ - NAMED QUERY
    @Override
    public Optional<Pedido> readByNumberNamed(String numero) {
        TypedQuery<Pedido> miQuery = this.entityManager.createNamedQuery("Pedido.buscarPorNumero", Pedido.class);
        miQuery.setParameter("numero", numero);
        Pedido pedido = null;
        if (!miQuery.getResultList().isEmpty()) {
            pedido = miQuery.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    @Override
    public Optional<Pedido> readByProductNamed(String producto) {
        TypedQuery<Pedido> miQuery = this.entityManager.createNamedQuery("Pedido.buscarPorProducto", Pedido.class);
        miQuery.setParameter("producto", producto);
        Pedido pedido = null;
        if (!miQuery.getResultList().isEmpty()) {
            pedido = miQuery.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    // READ - NAMED NATIVE QUERY
    @Override
    public Optional<Pedido> readByNumberNamedNative(String numero) {
        TypedQuery<Pedido> miQuery = this.entityManager.createNamedQuery("Pedido.buscarPorNumeroNamedNative",
                Pedido.class);
        miQuery.setParameter("numero", numero);
        Pedido pedido = null;
        if (!miQuery.getResultList().isEmpty()) {
            pedido = miQuery.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    @Override
    public Optional<Pedido> readByProductNamedNative(String producto) {
        TypedQuery<Pedido> miQuery = this.entityManager.createNamedQuery("Pedido.buscarPorProductoNamedNative",
                Pedido.class);
        miQuery.setParameter("producto", producto);
        Pedido pedido = null;
        if (!miQuery.getResultList().isEmpty()) {
            pedido = miQuery.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    @Override
    public void update(Pedido pedido) {
        this.entityManager.merge(pedido);
    }

    @Override
    public void delete(Integer id) {
        Optional<Pedido> pedido = this.read(id);
        pedido.ifPresent(this.entityManager::remove);
    }

    @Override
    public Optional<Pedido> readByNumberCriteria(String numero) {
        // Crear clase CriteriaBuilder QUE permite construir consultas de manera programática
        CriteriaBuilder miBuilder = this.entityManager.getCriteriaBuilder();
        // Definir el resutlado de lo que va a responder la consulta
        CriteriaQuery<Pedido> miQuery = miBuilder.createQuery(Pedido.class);
        //Definir la tabla de la que se va a consultar
        Root<Pedido> entidad = miQuery.from(Pedido.class);
        //Crear las condiciones de la consulta. Cada condicion es un predicado con and() o es or()
        Predicate condicion = miBuilder.equal(entidad.get("numero"), numero);
        //Definir el SELECT de la consulta
        miQuery.select(entidad).where(condicion);

        TypedQuery<Pedido> query = this.entityManager.createQuery(miQuery);
        Pedido pedido = null;
        if (!query.getResultList().isEmpty()) {
            pedido = query.getResultList().get(0);
        }
        return Optional.ofNullable(pedido);
    }

    @Override
    public List<Pedido> readAllFiltros(String numero, String producto, Double precioMinimo) {
        // Crear clase CriteriaBuilder QUE permite construir consultas de manera programática
        CriteriaBuilder miBuilder = this.entityManager.getCriteriaBuilder();
        // Definir el resutlado de lo que va a responder la consulta
        CriteriaQuery<Pedido> miQuery = miBuilder.createQuery(Pedido.class);
        //Definir la tabla de la que se va a consultar
        Root<Pedido> entidad = miQuery.from(Pedido.class);

        List<Predicate> condiciones = new ArrayList<>();

        //numero = numero
        if (numero !=null){
            Predicate condicionNumero = miBuilder.equal(entidad.get("numero"), numero);
            condiciones.add(condicionNumero);
        }

        //precio >= precioMinimo
        if (precioMinimo != null){
            Predicate condicionPrecio = miBuilder.greaterThanOrEqualTo(entidad.get("precio"), precioMinimo);
            condiciones.add(condicionPrecio);
        }

        Predicate condicionNumero = miBuilder.equal(entidad.get("numero"), numero);
        condiciones.add(condicionNumero);

        Predicate condicionProducto = miBuilder.like(entidad.get("producto"), "%" + producto + "%");
        condiciones.add(condicionProducto);

        Predicate condicionPrecio = miBuilder.greaterThanOrEqualTo(entidad.get("precio"), precioMinimo);
        condiciones.add(condicionPrecio);

        miQuery.select(entidad).where(condiciones);

        TypedQuery<Pedido> query = this.entityManager.createQuery(miQuery);
        return query.getResultList();
    }

}
