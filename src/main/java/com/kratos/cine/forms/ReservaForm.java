package com.kratos.cine.forms;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReservaForm {

    @NotNull(message = "Seleccione una función.")
    private Long funcionId;

    @NotNull(message = "Indique la cantidad de entradas.")
    @Min(value = 1, message = "La cantidad debe ser al menos 1.")
    @Max(value = 1000, message = "La cantidad indicada no es válida.")
    private Integer cantidad = 1;

    public Long getFuncionId() {
        return funcionId;
    }

    public void setFuncionId(Long funcionId) {
        this.funcionId = funcionId;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
