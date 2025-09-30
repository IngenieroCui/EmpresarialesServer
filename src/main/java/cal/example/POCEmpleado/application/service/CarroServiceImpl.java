package cal.example.POCEmpleado.application.service;

import cal.example.POCEmpleado.domain.repository.ICarroRepository;
import cal.example.POCEmpleado.domain.service.ICarroService;
import cal.example.POCEmpleado.model.Carro;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de dominio de Carros (Hexagonal Architecture)
 */
@Service
public class CarroServiceImpl implements ICarroService {

    private final ICarroRepository carroRepository;

    @Autowired
    public CarroServiceImpl(ICarroRepository carroRepository) {
        this.carroRepository = carroRepository;
    }

    @Override
    public Carro crearCarro(Carro carro) {
        if (carro == null) {
            throw new IllegalArgumentException("El carro no puede ser nulo");
        }

        if (carroRepository.existsByPlaca(carro.getPlaca())) {
            throw new RuntimeException("Ya existe un carro con la placa: " + carro.getPlaca());
        }

        // Establecer fecha de registro si no está definida
        if (carro.getFechaRegistro() == null) {
            carro.setFechaRegistro(LocalDateTime.now());
        }

        return carroRepository.save(carro);
    }

    @Override
    public Optional<Carro> buscarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede ser nula o vacía");
        }
        return carroRepository.findByPlaca(placa);
    }

    @Override
    public List<Carro> obtenerTodosLosCarros() {
        return carroRepository.findAll();
    }

    @Override
    public List<Carro> buscarPorMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca no puede ser nula o vacía");
        }
        return carroRepository.findByMarca(marca);
    }

    @Override
    public List<Carro> buscarPorAnio(int anio) {
        if (anio < 1950 || anio > 2025) {
            throw new IllegalArgumentException("El año debe estar entre 1950 y 2025");
        }
        return carroRepository.findByAnio(anio);
    }

    @Override
    public List<Carro> buscarPorRangoPrecio(double precioMin, double precioMax) {
        if (precioMin < 0 || precioMax < 0 || precioMin > precioMax) {
            throw new IllegalArgumentException("El rango de precios no es válido");
        }
        return carroRepository.findByPrecioRange(precioMin, precioMax);
    }

    @Override
    public Carro actualizarCarro(String placa, Carro carroActualizado) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede ser nula o vacía");
        }

        if (carroActualizado == null) {
            throw new IllegalArgumentException("Los datos del carro no pueden ser nulos");
        }

        Optional<Carro> carroExistente = carroRepository.findByPlaca(placa);
        if (carroExistente.isEmpty()) {
            throw new RuntimeException("No existe un carro con la placa: " + placa);
        }

        // Mantener la fecha de registro original
        carroActualizado.setFechaRegistro(carroExistente.get().getFechaRegistro());
        carroActualizado.setPlaca(placa); // Asegurar que la placa no cambie

        return carroRepository.update(carroActualizado);
    }

    @Override
    public boolean eliminarCarro(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa no puede ser nula o vacía");
        }

        if (!carroRepository.existsByPlaca(placa)) {
            throw new RuntimeException("No existe un carro con la placa: " + placa);
        }

        return carroRepository.deleteByPlaca(placa);
    }

    @Override
    public double calcularValorComercial(String placa) {
        Optional<Carro> carro = buscarPorPlaca(placa);
        if (carro.isEmpty()) {
            throw new RuntimeException("No existe un carro con la placa: " + placa);
        }
        return carro.get().calcularValorComercial();
    }

    @Override
    public long contarCarros() {
        return carroRepository.count();
    }

    @Override
    public double obtenerPrecioPromedio() {
        List<Carro> carros = carroRepository.findAll();
        if (carros.isEmpty()) {
            return 0.0;
        }

        return carros.stream()
                .mapToDouble(Carro::getPrecio)
                .average()
                .orElse(0.0);
    }
}
