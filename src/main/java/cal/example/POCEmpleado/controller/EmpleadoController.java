package cal.example.POCEmpleado.controller;

import cal.example.POCEmpleado.errors.ErrorMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/empleados")
public class EmpleadoController {

    @GetMapping(value = "/healthCheck")
    public String healthCheck() {
        return "Status Ok!";
    }

    //No utilizar!
    @GetMapping(value = "/getSalary")
    public Double getSalary( Double baseSalary) throws Exception{
        if (baseSalary == null){
            throw new Exception("Error en parámetro");
        }
        return baseSalary * 1.2;
    }

    @GetMapping(value = "/getSalary2/{baseSalary}")
    public double getSalary2(@PathVariable("baseSalary") double baseSalary) {
        return baseSalary * 1.3;
    }

    @GetMapping(value = "/getSalary3")
    public double getSalary3(@RequestParam("baseSalary") Optional<Double> baseSalary) throws Exception {
        if (baseSalary.isEmpty()){
            throw new Exception("Error en parámetro");
        }
        return baseSalary.get() * 1.4;
    }

    private String formatMessage(BindingResult result){
        List<Map<String,String>> errores = result.getFieldErrors().stream()
                .map(err -> {
                    Map<String,String> error = new HashMap<>();
                    error.put(err.getField(), err.getDefaultMessage());
                    return error;
                }).collect(Collectors.toList());

        ErrorMessage errorMessage = ErrorMessage.builder()
                .code("01")
                .mensajes(errores)
                .build();

        ObjectMapper mapper = new ObjectMapper();
        String jsonString = "";
        try {
            jsonString = mapper.writeValueAsString(errorMessage);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        return jsonString;
    }
}
