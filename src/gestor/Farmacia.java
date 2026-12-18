package gestor;

import enums.TipoMedicamento;
import enums.TipoVenta;
import modelo.*;

import java.time.LocalDate;
import util.Validaciones;
import java.time.YearMonth;
import java.util.ArrayList;

public class Farmacia {
    private String nombre;
    private String direccion;
    private ArrayList<Medicamento> inventario;
    private ArrayList<Paciente> pacientes;
    private ArrayList<NucleoFamiliar> nucleosFamiliares;
    private ArrayList<Venta> ventas;
    private ArrayList<Medico> medicos;
    private ArrayList<Receta> recetas;

    public Farmacia(String nombre, String direccion) {
        setNombre(nombre);
        setDireccion(direccion);
        inventario = new ArrayList<Medicamento>();
        pacientes = new ArrayList<Paciente>();
        nucleosFamiliares = new ArrayList<NucleoFamiliar>();
        ventas = new ArrayList<Venta>();
        medicos = new ArrayList<Medico>();
        recetas = new ArrayList<Receta>();
    }
    public void setNombre(String nombre){
    	this.nombre = Validaciones.nombre(nombre, "El nombre de la farmacia");
    }
    
    public void setDireccion(String direccion){
    	this.direccion = Validaciones.direccion(direccion, "La dirección de la farmacia");
    }

    public String getNombre() { 
    	return nombre; 
    }
    public String getDireccion() { 
    	return direccion; 
    }
    public ArrayList<Medicamento> getInventario() { 
    	return inventario;
    }
    public ArrayList<Paciente> getPacientes() { 
    	return pacientes;
    }
    public ArrayList<NucleoFamiliar> getNucleosFamiliares() {
    	return nucleosFamiliares;
    }
    public ArrayList<Venta> getVentas() {
    	return ventas; 
    }

    // ==================== MEDICAMENTOS ====================
    public void registrarMedicamento(Medicamento m) {
        if (m == null) throw new IllegalArgumentException("Medicamento nulo");
        if (inventario.contains(m)) {
            throw new IllegalStateException("Ya existe un medicamento con ese nombre común y presentación");
        }
        inventario.add(m);
    }

    public Medicamento buscarMedicamento(String nombreComun, String presentacion) {
        Medicamento encontrado = null;
        boolean hallado = false;
        for (int i = 0; i < inventario.size() && !hallado; i++) {
            Medicamento m = inventario.get(i);
            if (m.getNombreComun().equalsIgnoreCase(nombreComun) && m.getPresentacion().equalsIgnoreCase(presentacion)) {
                encontrado = m;
                hallado = true;
            }
        }
        return encontrado;
    }

    // ==================== PACIENTES ====================
    public void registrarPaciente(Paciente p) {
        if (p == null) throw new IllegalArgumentException("Paciente nulo");
        if (existeCarnetPersona(p.getCarnetIdentidad())) {
            throw new IllegalStateException("Ya existe una persona registrada con el carné de identidad "+ p.getCarnetIdentidad() + ". Cada persona debe tener un carné único.");
        }
        pacientes.add(p);
    }

    // MEtodo para saber si el carnet pertenece al paciente o al jefe de algún núcleo. 
    public boolean existeCarnetPersona(String carnet) {
        boolean existe = false;
        if (carnet != null) {
            for (int i = 0; i < pacientes.size() && !existe; i++) {
                if (pacientes.get(i).getCarnetIdentidad().equalsIgnoreCase(carnet)) {
                    existe = true;
                }
            }
            for (int i = 0; i < nucleosFamiliares.size() && !existe; i++) {
                JefeNucleo jefe = nucleosFamiliares.get(i).getJefeNucleo();
                if (jefe != null && jefe.getCarnetIdentidad().equalsIgnoreCase(carnet)) {
                    existe = true;
                }
            }
        }
        return existe;
    }

    public void registrarNucleo(NucleoFamiliar n) {
        if (n == null) throw new IllegalArgumentException("Núcleo nulo");
        if (existeIdentificadorNucleo(n.getIdentificador())) {
            throw new IllegalStateException("Ya existe un núcleo familiar con el identificador " + n.getIdentificador() + ". Cada núcleo debe tener un identificador único.");
        }
        if (n.getJefeNucleo() != null && existeCarnetPersona(n.getJefeNucleo().getCarnetIdentidad())) {
            throw new IllegalStateException("El carné del jefe de núcleo " + n.getJefeNucleo().getCarnetIdentidad()+ " ya está registrado. Cada persona debe tener un carné único.");
        }
        nucleosFamiliares.add(n);
    }

    // Metodo para saber si el id pertenece a núcleo familiar. 
    public boolean existeIdentificadorNucleo(String identificador) {
        boolean existe = false;
        if (identificador != null) {
            for (int i = 0; i < nucleosFamiliares.size() && !existe; i++) {
                if (nucleosFamiliares.get(i).getIdentificador().equalsIgnoreCase(identificador)) {
                    existe = true;
                }
            }
        }
        return existe;
    }

    public void registrarMedico(Medico m) {
        if (m == null) throw new IllegalArgumentException("Médico nulo");
        ArrayList<Medico> existentes = generarListadoMedicos();
        for (int i = 0; i < existentes.size(); i++) {
            if (existentes.get(i) != m && existentes.get(i).getIdentificacion().equalsIgnoreCase(m.getIdentificacion())) {
                throw new IllegalStateException("Ya existe un médico con la identificación " + m.getIdentificacion() + ". Cada médico debe tener una identificación única.");
            }
        }
        medicos.add(m);
    }

    public ArrayList<Medico> getMedicos() {
        return medicos;
    }

    // ==================== VENTAS ====================

    // Venta liberada: solo se sabe qué medicamento quiere el paciente. 
 
    public VentaMedicamento realizarVentaLiberada(ArrayList<DetalleVenta> detalles) {
        return realizarVentaLiberada(null, detalles);
    }

    public VentaMedicamento realizarVentaLiberada(Paciente paciente,ArrayList<DetalleVenta> detalles) {
        VentaMedicamento venta = new VentaMedicamento(paciente, TipoVenta.LIBERADA);
        venta.setDetalles(detalles);
        venta.setFecha(LocalDate.now());
        // El paciente puede ser null en venta liberada
        if (!venta.validarVenta()) {
            throw new IllegalStateException("No se puede realizar la venta liberada");
        }
        venta.setMontoTotal(venta.calcularMonto());
        actualizarInventario(detalles);
        ventas.add(venta);
        return venta;
    }
    
    // Venta con prescripción: requiere receta válida (≤ 30 días) y paciente. 
    public VentaMedicamento realizarVentaPrescripcion(Receta receta, Paciente paciente) {
        if (receta == null) throw new IllegalArgumentException("Receta nula");

        VentaMedicamento venta = new VentaMedicamento(paciente, TipoVenta.PRESCRIPCION);
        venta.setReceta(receta);

        ArrayList<DetalleVenta> detalles = new ArrayList<>();
        for (DetalleReceta dr : receta.getMedicamentos()) {
            detalles.add(new DetalleVenta(dr.getMedicamento(), dr.getCantidad()));
        }
        venta.setDetalles(detalles);
        venta.setFecha(LocalDate.now());

        if (!venta.validarVenta()) {
            throw new IllegalStateException("Receta inválida o sin existencia suficiente");
        }

        double monto = venta.calcularMonto();
        venta.setMontoTotal(monto);
        receta.setImporteTotal(monto);
        actualizarInventario(detalles);
        ventas.add(venta);
        if (!recetas.contains(receta)) {
            registrarReceta(receta);
        }
        return venta;
    }

    // Venta por tarjetón: solo medicamentos controlados autorizados. 
    public VentaMedicamento realizarVentaTarjeton(Tarjeton tarjeton,ArrayList<DetalleVenta> detalles) {
        if (tarjeton == null) throw new IllegalArgumentException("Tarjetón nulo");
        actualizarTarjetonesInactivos();

        VentaMedicamento venta = new VentaMedicamento(tarjeton.getPaciente(), TipoVenta.TARJETON);
        venta.setTarjeton(tarjeton);
        venta.setDetalles(detalles);
        venta.setFecha(LocalDate.now());

        if (!venta.validarVenta()) {
            throw new IllegalStateException("No se puede realizar la venta por tarjetón");
        }

        venta.setMontoTotal(venta.calcularMonto());

        // Registrar las compras mensuales en cada DetalleTarjeton
        for (DetalleVenta dv : detalles) {
        	for (DetalleTarjeton dt : tarjeton.getMedicamentos()) {
        		if (dt.getMedicamento().getNombreComun() .equalsIgnoreCase(dv.getMedicamento().getNombreComun())) {
        			dt.registrarCompra(new CompraMensual(LocalDate.now(), dv.getCantidad()));
        		}
        	}
        }

        actualizarInventario(detalles);
        ventas.add(venta);
        return venta;
    }

    // Venta de almohadillas sanitarias a un núcleo familiar. 
    public VentaAlmohadilla venderAlmohadillas(NucleoFamiliar nucleo, double precioUnitario) {
        if (nucleo == null) throw new IllegalArgumentException("Núcleo nulo");

        // No se puede vender más de una vez al mes al mismo núcleo
        if (yaVendioAlmohadillasEsteMes(nucleo)) {
            throw new IllegalStateException("Ya se vendieron almohadillas a este núcleo este mes");
        }

        VentaAlmohadilla venta = new VentaAlmohadilla(nucleo, precioUnitario);
        venta.setFecha(LocalDate.now());

        if (!venta.validarVenta()) {
            throw new IllegalStateException("No se puede realizar la venta de almohadillas");
        }

        venta.setMontoTotal(venta.calcularMonto());
        ventas.add(venta);
        return venta;
    }

    // Verifica si ya se vendieron almohadillas a ese núcleo en el mes actual. 
    public boolean yaVendioAlmohadillasEsteMes(NucleoFamiliar nucleo) {
        YearMonth mesActual = YearMonth.now();
        boolean yaVendio = false;
        for (int i = 0; i < ventas.size() && !yaVendio; i++) {
            Venta v = ventas.get(i);
            if (v instanceof VentaAlmohadilla) {
                VentaAlmohadilla va = (VentaAlmohadilla) v;
                if (va.getNucleoFamiliar().getIdentificador().equalsIgnoreCase(nucleo.getIdentificador())&& YearMonth.from(va.getFecha()).equals(mesActual)) {
                    yaVendio = true;
                }
            }
        }
        return yaVendio;
    }

    // Listado único de ventas de medicamentos y almohadillas. 
    public ArrayList<Venta> generarListadoVentas() {
        return new ArrayList<>(ventas);
    }

    // Reduce el inventario tras una venta de medicamentos. 
    private void actualizarInventario(ArrayList<DetalleVenta> detalles) {
        for (DetalleVenta dv : detalles) {
            dv.getMedicamento().reducirExistencia(dv.getCantidad());
        }
    }

    // ==================== LISTADOS GENERALES ====================

    // Todos los tarjetones registrados en los pacientes controlados. 
    public ArrayList<Tarjeton> generarListadoTarjetones() {
        actualizarTarjetonesInactivos();
        ArrayList<Tarjeton> resultado = new ArrayList<Tarjeton>();
        for (Paciente p : pacientes) {
            if (p instanceof PacienteControlado) {
                resultado.addAll(((PacienteControlado) p).getTarjetones());
            }
        }
        return resultado;
    }

    // Todas las recetas registradas (se crean al dispensar una prescripción). 
    public ArrayList<Receta> generarListadoRecetas() {
        ArrayList<Receta> resultado = new ArrayList<Receta>(recetas);
        for (Venta v : ventas) {
            if (v instanceof VentaMedicamento) {
                Receta r = ((VentaMedicamento) v).getReceta();
                if (r != null && !resultado.contains(r)) {
                    resultado.add(r);
                }
            }
        }
        return resultado;
    }

    // Listados de solo lectura para la capa de interfaz.
    public ArrayList<Medicamento> generarListadoMedicamentos() {
        return new ArrayList<Medicamento>(inventario);
    }

    public ArrayList<Paciente> generarListadoPacientes() {
        return new ArrayList<Paciente>(pacientes);
    }

    public ArrayList<NucleoFamiliar> generarListadoNucleos() {
        return new ArrayList<NucleoFamiliar>(nucleosFamiliares);
    }

    // Todos los médicos que aparecen en las recetas (sin repetir identificación). 
    public ArrayList<Medico> generarListadoMedicos() {
        ArrayList<Medico> resultado = new ArrayList<Medico>();
        for (Medico medico : medicos) {
            agregarMedicoUnico(resultado, medico);
        }
        for (Receta r : generarListadoRecetas()) {
            agregarMedicoUnico(resultado, r.getMedico());
        }
        return resultado;
    }

    private void agregarMedicoUnico(ArrayList<Medico> lista, Medico medico) {
        boolean repetido = false;
        if (medico != null) {
            for (int i = 0; i < lista.size() && !repetido; i++) {
                Medico existente = lista.get(i);
                if (existente.getIdentificacion().equalsIgnoreCase(medico.getIdentificacion())) {
                    repetido = true;
                }
            }
            if (!repetido) {
                lista.add(medico);
            }
        }
    }

    // ==================== ACTUALIZAR Y ELIMINAR ====================

    // Actualiza los datos de un medicamento conservando la referencia del objeto.
    public void actualizarMedicamento(Medicamento original, Medicamento datos) {
        if (original == null || datos == null) {
            throw new IllegalArgumentException("El medicamento no puede ser nulo");
        }
        if (!inventario.contains(original)) {
            throw new IllegalArgumentException("El medicamento no está registrado en el inventario");
        }
        boolean repetido = false;
        for (int i = 0; i < inventario.size() && !repetido; i++) {
            Medicamento otro = inventario.get(i);
            if (otro != original
                    && otro.getNombreComun().equalsIgnoreCase(datos.getNombreComun())
                    && otro.getPresentacion().equalsIgnoreCase(datos.getPresentacion())) {
                repetido = true;
            }
        }
        if (repetido) {
            throw new IllegalStateException("Ya existe otro medicamento con ese nombre común y presentación");
        }
        original.setNombreComun(datos.getNombreComun());
        original.setNombreCientifico(datos.getNombreCientifico());
        original.setPresentacion(datos.getPresentacion());
        original.setPrecio(datos.getPrecio());
        original.setTipoMedicamento(datos.getTipoMedicamento());
        original.setFortaleza(datos.getFortaleza());
        original.setTemperaturaAlmacenamiento(datos.getTemperaturaAlmacenamiento());
        original.setCantidadExistencia(datos.getCantidadExistencia());
        original.setFechaProduccion(datos.getFechaProduccion());
        original.setFechaVencimiento(datos.getFechaVencimiento());
    }

    // Elimina un medicamento del inventario si no tiene ventas ni tarjetones asociados.
    public void eliminarMedicamento(Medicamento medicamento) {
        if (medicamento == null) {
            throw new IllegalArgumentException("El medicamento no puede ser nulo");
        }
        boolean enUso = medicamentoEnTarjeton(medicamento);
        for (int i = 0; i < ventas.size() && !enUso; i++) {
            if (ventas.get(i) instanceof VentaMedicamento) {
                VentaMedicamento vm = (VentaMedicamento) ventas.get(i);
                for (int j = 0; j < vm.getDetalles().size() && !enUso; j++) {
                    if (vm.getDetalles().get(j).getMedicamento() == medicamento) {
                        enUso = true;
                    }
                }
            }
        }
        if (enUso) {
            throw new IllegalStateException("No se puede eliminar: el medicamento tiene ventas o tarjetones asociados");
        }
        if (!inventario.remove(medicamento)) {
            throw new IllegalArgumentException("El medicamento no está registrado en el inventario");
        }
    }

    private boolean medicamentoEnTarjeton(Medicamento medicamento) {
        ArrayList<Tarjeton> tarjetones = generarListadoTarjetones();
        boolean encontrado = false;
        for (int i = 0; i < tarjetones.size() && !encontrado; i++) {
            for (int j = 0; j < tarjetones.get(i).getMedicamentos().size() && !encontrado; j++) {
                if (tarjetones.get(i).getMedicamentos().get(j).getMedicamento() == medicamento) {
                    encontrado = true;
                }
            }
        }
        return encontrado;
    }

    // Actualiza los datos de un paciente (incluida la patología si es controlado).
    public void actualizarPaciente(Paciente paciente, String nombre, String carnet, String direccion, String patologia) {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente no puede ser nulo");
        }
        if (!paciente.getCarnetIdentidad().equalsIgnoreCase(carnet) && existeCarnetPersona(carnet)) {
            throw new IllegalStateException("Ya existe una persona registrada con el carné de identidad " + carnet + ". Cada persona debe tener un carné único.");
        }
        paciente.setNombre(nombre);
        paciente.setCarnetIdentidad(carnet);
        paciente.setDireccion(direccion);
        if (paciente instanceof PacienteControlado) {
            ((PacienteControlado) paciente).setPatologia(patologia);
        }
    }

    // Elimina un paciente que no tenga ventas, tarjetones ni vínculos con núcleos.
    public void eliminarPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente no puede ser nulo");
        }
        boolean enUso = esBeneficiaria(paciente);
        if (paciente instanceof PacienteControlado && !((PacienteControlado) paciente).getTarjetones().isEmpty()) {
            enUso = true;
        }
        for (int i = 0; i < ventas.size() && !enUso; i++) {
            if (ventas.get(i) instanceof VentaMedicamento) {
                VentaMedicamento vm = (VentaMedicamento) ventas.get(i);
                if (vm.getPaciente() == paciente) {
                    enUso = true;
                }
            }
        }
        if (enUso) {
            throw new IllegalStateException("No se puede eliminar: el paciente tiene tarjetones, ventas o pertenece a un núcleo familiar");
        }
        if (!pacientes.remove(paciente)) {
            throw new IllegalArgumentException("El paciente no está registrado");
        }
    }

    // Actualiza un núcleo familiar y los datos de su jefe.
    public void actualizarNucleo(NucleoFamiliar nucleo, String identificador, String direccion, String nombreJefe, String carnetJefe) {
        if (nucleo == null) {
            throw new IllegalArgumentException("El núcleo familiar no puede ser nulo");
        }
        if (!nucleo.getIdentificador().equalsIgnoreCase(identificador) && existeIdentificadorNucleo(identificador)) {
            throw new IllegalStateException("Ya existe un núcleo familiar con el identificador " + identificador + ". Cada núcleo debe tener un identificador único.");
        }
        JefeNucleo jefe = nucleo.getJefeNucleo();
        if (!jefe.getCarnetIdentidad().equalsIgnoreCase(carnetJefe) && existeCarnetPersona(carnetJefe)) {
            throw new IllegalStateException("El carné del jefe de núcleo " + carnetJefe + " ya está registrado. Cada persona debe tener un carné único.");
        }
        nucleo.setIdentificador(identificador);
        nucleo.setDireccionVivienda(direccion);
        jefe.setNombre(nombreJefe);
        jefe.setCarnetIdentidad(carnetJefe);
        jefe.setDireccion(direccion);
    }

    // Elimina un núcleo familiar del registro.
    public void eliminarNucleo(NucleoFamiliar nucleo) {
        if (nucleo == null) {
            throw new IllegalArgumentException("El núcleo familiar no puede ser nulo");
        }
        if (!nucleosFamiliares.remove(nucleo)) {
            throw new IllegalArgumentException("El núcleo familiar no está registrado");
        }
    }

    // Actualiza los datos de un médico conservando la referencia del objeto.
    public void actualizarMedico(Medico medico, String nombre, String identificacion) {
        if (medico == null) {
            throw new IllegalArgumentException("El médico no puede ser nulo");
        }
        boolean repetido = false;
        ArrayList<Medico> existentes = generarListadoMedicos();
        for (int i = 0; i < existentes.size() && !repetido; i++) {
            Medico otro = existentes.get(i);
            if (otro != medico && otro.getIdentificacion().equalsIgnoreCase(identificacion)) {
                repetido = true;
            }
        }
        if (repetido) {
            throw new IllegalStateException("Ya existe un médico con la identificación " + identificacion + ". Cada médico debe tener una identificación única.");
        }
        medico.setNombre(nombre);
        medico.setIdentificacion(identificacion);
    }

    // Elimina un médico que no tenga recetas asociadas.
    public void eliminarMedico(Medico medico) {
        if (medico == null) {
            throw new IllegalArgumentException("El médico no puede ser nulo");
        }
        boolean enUso = false;
        ArrayList<Receta> listaRecetas = generarListadoRecetas();
        for (int i = 0; i < listaRecetas.size() && !enUso; i++) {
            if (listaRecetas.get(i).getMedico() == medico) {
                enUso = true;
            }
        }
        if (enUso) {
            throw new IllegalStateException("No se puede eliminar: el médico tiene recetas asociadas");
        }
        if (!medicos.remove(medico)) {
            throw new IllegalArgumentException("El médico no está registrado");
        }
    }

    // Registra un tarjetón en el paciente controlado que lo posee.
    public void registrarTarjeton(Tarjeton tarjeton) {
        if (tarjeton == null || tarjeton.getPaciente() == null) {
            throw new IllegalArgumentException("El tarjetón y su paciente controlado no pueden ser nulos");
        }
        if (!pacientes.contains(tarjeton.getPaciente())) {
            throw new IllegalArgumentException("El paciente controlado del tarjetón no está registrado");
        }
        if (tarjeton.getPaciente().getTarjetones().contains(tarjeton)) {
            throw new IllegalStateException("El tarjetón ya está registrado en ese paciente");
        }
        tarjeton.getPaciente().agregarTarjeton(tarjeton);
    }

    // Elimina un tarjetón del paciente controlado que lo posee.
    public void eliminarTarjeton(Tarjeton tarjeton) {
        if (tarjeton == null || tarjeton.getPaciente() == null) {
            throw new IllegalArgumentException("El tarjetón y su paciente controlado no pueden ser nulos");
        }
        if (!tarjeton.getPaciente().getTarjetones().remove(tarjeton)) {
            throw new IllegalArgumentException("El tarjetón no está registrado");
        }
    }

    // Elimina una venta y devuelve la existencia de los medicamentos al inventario.
    public void eliminarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        if (!ventas.contains(venta)) {
            throw new IllegalArgumentException("La venta no está registrada");
        }
        if (venta instanceof VentaMedicamento) {
            VentaMedicamento vm = (VentaMedicamento) venta;
            for (int i = 0; i < vm.getDetalles().size(); i++) {
                DetalleVenta detalle = vm.getDetalles().get(i);
                Medicamento medicamento = detalle.getMedicamento();
                medicamento.setCantidadExistencia(medicamento.getCantidadExistencia() + detalle.getCantidad());
            }
            if (vm.getTarjeton() != null) {
                for (int i = 0; i < vm.getDetalles().size(); i++) {
                    DetalleVenta detalle = vm.getDetalles().get(i);
                    for (int j = 0; j < vm.getTarjeton().getMedicamentos().size(); j++) {
                        DetalleTarjeton dt = vm.getTarjeton().getMedicamentos().get(j);
                        if (dt.getMedicamento().getNombreComun().equalsIgnoreCase(detalle.getMedicamento().getNombreComun())) {
                            dt.eliminarUltimaCompra();
                        }
                    }
                }
            }
            if (vm.getReceta() != null) {
                recetas.remove(vm.getReceta());
            }
        }
        ventas.remove(venta);
    }

    // Registra una receta médica para su control y listado.
    public void registrarReceta(Receta receta) {
        if (receta == null) {
            throw new IllegalArgumentException("La receta no puede ser nula");
        }
        if (receta.getMedico() == null) {
            throw new IllegalArgumentException("La receta debe tener un médico");
        }
        if (recetas.contains(receta)) {
            throw new IllegalStateException("La receta ya está registrada");
        }
        recetas.add(receta);
    }

    // Elimina una receta y, si ya se dispensó, la venta asociada.
    public void eliminarReceta(Receta receta) {
        if (receta == null) {
            throw new IllegalArgumentException("La receta no puede ser nula");
        }
        VentaMedicamento asociada = null;
        for (int i = 0; i < ventas.size() && asociada == null; i++) {
            if (ventas.get(i) instanceof VentaMedicamento) {
                VentaMedicamento vm = (VentaMedicamento) ventas.get(i);
                if (vm.getReceta() == receta) {
                    asociada = vm;
                }
            }
        }
        if (asociada != null) {
            eliminarVenta(asociada);
        } else if (!recetas.remove(receta)) {
            throw new IllegalArgumentException("La receta no está registrada");
        }
    }

    // Desactiva los tarjetones cuyos medicamentos llevan tres meses sin comprarse.
    public void actualizarTarjetonesInactivos() {
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente paciente = pacientes.get(i);
            if (paciente instanceof PacienteControlado) {
                ((PacienteControlado) paciente).verificarInactividad();
            }
        }
    }

    // Actualiza los datos de un tarjetón (paciente, dirección, fechas y estado activo).
    public void actualizarTarjeton(Tarjeton tarjeton, String nombrePaciente, String direccionPaciente,
            LocalDate fechaExpedicion, LocalDate fechaVencimiento, boolean activo) {
        if (tarjeton == null) {
            throw new IllegalArgumentException("El tarjetón no puede ser nulo");
        }
        if (nombrePaciente == null || nombrePaciente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del paciente del tarjetón no puede quedar vacío");
        }
        if (direccionPaciente == null || direccionPaciente.trim().isEmpty()) {
            throw new IllegalArgumentException("La dirección del paciente del tarjetón no puede quedar vacía");
        }
        if (fechaExpedicion == null) {
            throw new IllegalArgumentException("La fecha de expedición del tarjetón no puede estar vacía");
        }
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento del tarjetón no puede estar vacía");
        }
        if (fechaVencimiento.isBefore(fechaExpedicion)) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a la expedición");
        }
        tarjeton.setNombrePaciente(nombrePaciente);
        tarjeton.setDireccionPaciente(direccionPaciente);
        tarjeton.setFechaExpedicion(fechaExpedicion);
        tarjeton.setFechaVencimiento(fechaVencimiento);
        tarjeton.setActivo(activo);
    }

    // Actualiza la fecha y el monto total de una venta.
    public void actualizarVenta(Venta venta, LocalDate fecha, double montoTotal) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la venta no puede estar vacía");
        }
        venta.setFecha(fecha);
        venta.setMontoTotal(montoTotal);
    }

    // Actualiza los datos de una receta (fechas y médico).
    public void actualizarReceta(Receta receta, LocalDate fechaExpedicion, LocalDate fechaCompra, Medico medico) {
        if (receta == null) {
            throw new IllegalArgumentException("La receta no puede ser nula");
        }
        if (fechaExpedicion == null) {
            throw new IllegalArgumentException("La fecha de expedición no puede estar vacía");
        }
        if (fechaCompra == null) {
            throw new IllegalArgumentException("La fecha de compra no puede estar vacía");
        }
        if (medico == null) {
            throw new IllegalArgumentException("El médico no puede ser nulo");
        }
        receta.setFechaExpedicionReceta(fechaExpedicion);
        receta.setFechaCompra(fechaCompra);
        receta.setMedico(medico);
    }

    // ==================== REPORTES ====================

    // Reporte 1: medicamentos con la menor cantidad en existencia. 
    public ArrayList<Medicamento> medicamentosMenorExistencia() {
        ArrayList<Medicamento> resultado = new ArrayList<Medicamento>();
        int menor = Integer.MAX_VALUE;
        for (Medicamento m : inventario) {
            if (m.getCantidadExistencia() < menor) {
                menor = m.getCantidadExistencia();
            }
        }
        for (Medicamento m : inventario) {
            if (m.getCantidadExistencia() == menor) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    // Parte del reporte 1: medicamentos con existencia menor o igual al límite. 
    public ArrayList<Medicamento> medicamentosProximosAgotarse(int limite) {
        ArrayList<Medicamento> resultado = new ArrayList<Medicamento>();
        for (Medicamento m : inventario) {
            if (m.getCantidadExistencia() <= limite) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    // Reporte 2: ventas realizadas en el mes actual. 
    public ArrayList<Venta> ventasDelMes() {
        ArrayList<Venta> resultado = new ArrayList<Venta>();
        YearMonth mesActual = YearMonth.now();
        for (Venta v : ventas) {
            if (v.getFecha() != null && YearMonth.from(v.getFecha()).equals(mesActual)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    // Reporte 2 (filtrado): ventas del mes de un tipo determinado. 
    public ArrayList<Venta> ventasDelMesPorTipo(TipoVenta tipo) {
        ArrayList<Venta> resultado = new ArrayList<Venta>();
        if (tipo != null) {
            for (Venta v : ventasDelMes()) {
                if (v.getTipoVenta() == tipo) {
                    resultado.add(v);
                }
            }
        }
        return resultado;
    }

    // Reporte 2: monto recaudado en el mes por tipo de venta. 
    public double montoTotalVentasDelMesPorTipo(TipoVenta tipo) {
        double total = 0.0;
        for (Venta v : ventasDelMesPorTipo(tipo)) {
            total += v.getMontoTotal();
        }
        return total;
    }

    // Reporte 2: monto total recaudado en el mes (todos los tipos). 
    public double montoTotalVentasDelMes() {
        double total = 0.0;
        for (Venta v : ventasDelMes()) {
            total += v.getMontoTotal();
        }
        return total;
    }

    // Cantidad de ventas del mes por tipo  
    public int cantidadVentasDelMesPorTipo(TipoVenta tipo) {
        return ventasDelMesPorTipo(tipo).size();
    }

    // Reporte 3: pacientes controlados con al menos un tarjetón activo. 
    public ArrayList<PacienteControlado> pacientesConTarjetonActivo() {
        actualizarTarjetonesInactivos();
        ArrayList<PacienteControlado> resultado = new ArrayList<PacienteControlado>();
        for (Paciente p : pacientes) {
            if (p instanceof PacienteControlado && ((PacienteControlado) p).tarjetonActivo()) {
                resultado.add((PacienteControlado) p);
            }
        }
        return resultado;
    }

    // Reporte 3: pacientes controlados sin tarjetones activos. 
    public ArrayList<PacienteControlado> pacientesConTarjetonInactivo() {
        actualizarTarjetonesInactivos();
        ArrayList<PacienteControlado> resultado = new ArrayList<PacienteControlado>();
        for (Paciente p : pacientes) {
            if (p instanceof PacienteControlado && !((PacienteControlado) p).tarjetonActivo()) {
                resultado.add((PacienteControlado) p);
            }
        }
        return resultado;
    }

    // Reporte 4: núcleos familiares que tienen mujeres beneficiarias. 
    public ArrayList<NucleoFamiliar> nucleosConMujeresBeneficiarias() {
        ArrayList<NucleoFamiliar> resultado = new ArrayList<NucleoFamiliar>();
        for (NucleoFamiliar n : nucleosFamiliares) {
            if (n.cantidadMujeresBeneficiadas() > 0) {
                resultado.add(n);
            }
        }
        return resultado;
    }

    // Reporte 4: indica si el núcleo ya recibió almohadillas en el mes actual. 
    public boolean nucleoRecibioAlmohadillasEsteMes(NucleoFamiliar nucleo) {
        return yaVendioAlmohadillasEsteMes(nucleo);
    }

    // Indica si el paciente participa como mujer beneficiaria en algún núcleo. 
    public boolean esBeneficiaria(Paciente paciente) {
        boolean encontrada = false;
        if (paciente != null) {
            for (int i = 0; i < nucleosFamiliares.size() && !encontrada; i++) {
                NucleoFamiliar nucleo = nucleosFamiliares.get(i);
                for (int j = 0; j < nucleo.getMujeres().size() && !encontrada; j++) {
                    Mujer mujer = nucleo.getMujeres().get(j);
                    if (mujer.getPaciente().getCarnetIdentidad().equalsIgnoreCase(paciente.getCarnetIdentidad())) {
                        encontrada = true;
                    }
                }
            }
        }
        return encontrada;
    }

    // Registra a la paciente una sola vez y la referencia como beneficiaria del núcleo. 
    private void agregarBeneficiaria(NucleoFamiliar nucleo, String nombre, String carnet, String direccion, int edad) {
        Paciente paciente = new Paciente(nombre, carnet, direccion);
        registrarPaciente(paciente);
        nucleo.agregarMujer(new Mujer(paciente, edad));
    }

    // ==================== BÚSQUEDAS ====================

    // Busca un paciente por su carné de identidad. Devuelve null si no lo encuentra.
    public Paciente buscarPacientePorCarnet(String carnet) {
        Paciente resultado = null;
        if (carnet != null) {
            for (int i = 0; i < pacientes.size() && resultado == null; i++) {
                Paciente p = pacientes.get(i);
                if (p.getCarnetIdentidad().equalsIgnoreCase(carnet)) {
                    resultado = p;
                }
            }
        }
        return resultado;
    }

    // Busca pacientes cuyo nombre contenga el texto dado (sin distinguir mayúsculas ni minúsculas).
    public ArrayList<Paciente> buscarPacientePorNombre(String nombre) {
        ArrayList<Paciente> resultado = new ArrayList<Paciente>();
        if (nombre != null && !nombre.trim().isEmpty()) {
            String texto = nombre.trim().toLowerCase();
            for (int i = 0; i < pacientes.size(); i++) {
                Paciente p = pacientes.get(i);
                if (p.getNombre().toLowerCase().contains(texto)) {
                    resultado.add(p);
                }
            }
        }
        return resultado;
    }

    // Busca medicamentos cuyo nombre común contenga el texto dado.
    public ArrayList<Medicamento> buscarMedicamentoPorNombre(String nombre) {
        ArrayList<Medicamento> resultado = new ArrayList<Medicamento>();
        if (nombre != null && !nombre.trim().isEmpty()) {
            String texto = nombre.trim().toLowerCase();
            for (int i = 0; i < inventario.size(); i++) {
                Medicamento m = inventario.get(i);
                if (m.getNombreComun().toLowerCase().contains(texto)) {
                    resultado.add(m);
                }
            }
        }
        return resultado;
    }

    // Busca ventas realizadas en una fecha determinada.
    public ArrayList<Venta> buscarVentasPorFecha(LocalDate fecha) {
        ArrayList<Venta> resultado = new ArrayList<Venta>();
        if (fecha != null) {
            for (int i = 0; i < ventas.size(); i++) {
                Venta v = ventas.get(i);
                if (v.getFecha() != null && v.getFecha().equals(fecha)) {
                    resultado.add(v);
                }
            }
        }
        return resultado;
    }

    // Busca todas las ventas realizadas a un paciente determinado (por carné de identidad).
    public ArrayList<Venta> buscarVentasPorPaciente(Paciente paciente) {
        ArrayList<Venta> resultado = new ArrayList<Venta>();
        if (paciente != null) {
            String carnet = paciente.getCarnetIdentidad();
            for (int i = 0; i < ventas.size(); i++) {
                Venta v = ventas.get(i);
                if (v instanceof VentaMedicamento) {
                    VentaMedicamento vm = (VentaMedicamento) v;
                    if (vm.getPaciente() != null && vm.getPaciente().getCarnetIdentidad().equalsIgnoreCase(carnet)) {
                        resultado.add(v);
                    }
                }
            }
        }
        return resultado;
    }

    // Busca un médico por su identificación exacta. Devuelve null si no lo encuentra.
    public Medico buscarMedicoPorIdentificacion(String identificacion) {
        Medico resultado = null;
        if (identificacion != null) {
            for (int i = 0; i < medicos.size() && resultado == null; i++) {
                Medico m = medicos.get(i);
                if (m.getIdentificacion().equalsIgnoreCase(identificacion)) {
                    resultado = m;
                }
            }
        }
        return resultado;
    }

    // Busca recetas por la identificación del médico que las emitió.
    public ArrayList<Receta> buscarRecetasPorMedico(String idMedico) {
        ArrayList<Receta> resultado = new ArrayList<Receta>();
        if (idMedico != null && !idMedico.trim().isEmpty()) {
            String texto = idMedico.trim().toLowerCase();
            for (Receta r : generarListadoRecetas()) {
                Medico medico = r.getMedico();
                if (medico != null && medico.getIdentificacion().toLowerCase().contains(texto)) {
                    resultado.add(r);
                }
            }
        }
        return resultado;
    }

    // Busca un núcleo familiar por su identificador exacto. Devuelve null si no lo encuentra.
    public NucleoFamiliar buscarNucleoPorIdentificador(String identificador) {
        NucleoFamiliar resultado = null;
        if (identificador != null) {
            for (int i = 0; i < nucleosFamiliares.size() && resultado == null; i++) {
                NucleoFamiliar n = nucleosFamiliares.get(i);
                if (n.getIdentificador().equalsIgnoreCase(identificador)) {
                    resultado = n;
                }
            }
        }
        return resultado;
    }

    // Busca todas las ventas de un tipo determinado (sin filtro de mes).
    public ArrayList<Venta> buscarVentasPorTipo(TipoVenta tipo) {
        ArrayList<Venta> resultado = new ArrayList<Venta>();
        if (tipo != null) {
            for (int i = 0; i < ventas.size(); i++) {
                Venta v = ventas.get(i);
                if (v.getTipoVenta() == tipo) {
                    resultado.add(v);
                }
            }
        }
        return resultado;
    }

    // ==================== DATOS INICIALES ====================

    public void instancias() {
        if (!inventario.isEmpty()) {
            return;
        }

        Medicamento paracetamol = new Medicamento("Paracetamol", "Acetaminofén", "Tabletas", 5.50,TipoMedicamento.VENTA_LIBRE, 500, 25, 100, LocalDate.of(2025, 1, 10), LocalDate.of(2027, 1, 10));
        Medicamento amoxicilina = new Medicamento("Amoxicilina", "Amoxicilina trihidrato", "Cápsulas", 12.00,TipoMedicamento.CON_PRESCRIPCION, 500, 25, 40, LocalDate.of(2025, 2, 5), LocalDate.of(2027, 2, 5));
        Medicamento morfina = new Medicamento("Morfina", "Morfina HCl", "Tabletas", 20.00,TipoMedicamento.CONTROLADO, 10, 20, 8,LocalDate.of(2025, 3, 1), LocalDate.of(2027, 3, 1));
        Medicamento carbamazepina = new Medicamento("Carbamazepina", "Carbamazepina", "Tabletas", 18.50,TipoMedicamento.CONTROLADO, 200, 20, 12,LocalDate.of(2025, 4, 1), LocalDate.of(2027, 4, 1));
        Medicamento ibuprofeno = new Medicamento("Ibuprofeno", "Ácido ibuprofeno", "Jarabe", 7.25,TipoMedicamento.VENTA_LIBRE, 100, 20, 3, LocalDate.of(2025, 5, 1), LocalDate.of(2027, 5, 1));

        registrarMedicamento(paracetamol);
        registrarMedicamento(amoxicilina);
        registrarMedicamento(morfina);
        registrarMedicamento(carbamazepina);
        registrarMedicamento(ibuprofeno);

        PacienteControlado controlado = new PacienteControlado("Juan Pérez", "85010112345", "Calle 10 #100", "Dolor crónico");
        registrarPaciente(controlado);
        Tarjeton tarjeton = new Tarjeton("Juan Pérez", "Calle 10 #100",LocalDate.now(), LocalDate.now().plusYears(1), controlado);
        tarjeton.agregarMedicamento(new DetalleTarjeton(morfina, 30));
        controlado.agregarTarjeton(tarjeton);

        PacienteControlado inactivo = new PacienteControlado("María Soler", "86020223456", "Calle 12 #34", "Epilepsia");
        registrarPaciente(inactivo);
        Tarjeton tarjetonInactivo = new Tarjeton("María Soler", "Calle 12 #34",LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6), inactivo);
        tarjetonInactivo.agregarMedicamento(new DetalleTarjeton(carbamazepina, 30));
        tarjetonInactivo.desactivar();
        inactivo.agregarTarjeton(tarjetonInactivo);

        Paciente libre = new Paciente("Ana Gómez", "90030334567", "Calle 5 #50");
        registrarPaciente(libre);
        Paciente conReceta = new Paciente("Luis Torres", "91040445678", "Calle 7 #70");
        registrarPaciente(conReceta);

        ArrayList<DetalleVenta> detallesTarjeton = new ArrayList<DetalleVenta>();
        detallesTarjeton.add(new DetalleVenta(morfina, 2));
        realizarVentaTarjeton(tarjeton, detallesTarjeton);

        ArrayList<DetalleVenta> detallesLibre = new ArrayList<DetalleVenta>();
        detallesLibre.add(new DetalleVenta(paracetamol, 2));
        realizarVentaLiberada(libre, detallesLibre);

        Medico medico = new Medico("Dr. López", "MED-001");
        Receta receta = new Receta(LocalDate.now(), LocalDate.now().minusDays(10), medico);
        receta.agregarMedicamento(new DetalleReceta(amoxicilina, 3));
        realizarVentaPrescripcion(receta, conReceta);

        JefeNucleo jefe = new JefeNucleo("Carlos Ruiz", "78050556789", "Calle 8 #80");
        NucleoFamiliar nucleo = new NucleoFamiliar("Calle 8 #80", "NUC-001", jefe);
        agregarBeneficiaria(nucleo, "Rosa Ruiz", "98060667890", "Calle 8 #80", 25);
        agregarBeneficiaria(nucleo, "Lucía Ruiz", "02070778901", "Calle 8 #80", 15);
        registrarNucleo(nucleo);
        venderAlmohadillas(nucleo, 2.50);

        // ==================== DATOS AUTOMÁTICOS ADICIONALES ====================

        Medicamento dipirona = new Medicamento("Dipirona", "Metamizol sódico", "Tabletas", 4.80,TipoMedicamento.VENTA_LIBRE, 500, 25, 60,LocalDate.of(2025, 6, 1), LocalDate.of(2027, 6, 1));
        Medicamento loratadina = new Medicamento("Loratadina", "Loratadina", "Tabletas", 6.30,TipoMedicamento.VENTA_LIBRE, 10, 25, 45,LocalDate.of(2025, 6, 15), LocalDate.of(2027, 6, 15));
        Medicamento ciprofloxacino = new Medicamento("Ciprofloxacino", "Ciprofloxacino HCl", "Tabletas", 14.75,TipoMedicamento.CON_PRESCRIPCION, 500, 25, 18, LocalDate.of(2025, 7, 1), LocalDate.of(2027, 7, 1));
        Medicamento metformina = new Medicamento("Metformina", "Metformina HCl", "Tabletas", 9.40,TipoMedicamento.CON_PRESCRIPCION, 850, 25, 22, LocalDate.of(2025, 7, 10), LocalDate.of(2027, 7, 10));
        Medicamento diazepam = new Medicamento("Diazepam", "Diazepam", "Tabletas", 11.20,TipoMedicamento.CONTROLADO, 5, 20, 10,LocalDate.of(2025, 8, 1), LocalDate.of(2027, 8, 1));

        registrarMedicamento(dipirona);
        registrarMedicamento(loratadina);
        registrarMedicamento(ciprofloxacino);
        registrarMedicamento(metformina);
        registrarMedicamento(diazepam);

        PacienteControlado carmen = new PacienteControlado("Carmen Díaz", "87080889012", "Avenida 9 #12", "Ansiedad");
        registrarPaciente(carmen);
        Tarjeton tarjetonCarmen = new Tarjeton( "Carmen Díaz", "Avenida 9 #12",LocalDate.now(), LocalDate.now().plusYears(1), carmen);
        tarjetonCarmen.agregarMedicamento(new DetalleTarjeton(diazepam, 20));
        carmen.agregarTarjeton(tarjetonCarmen);

        // Carmen es paciente controlada y, con el mismo objeto Paciente, también mujer beneficiaria de un núcleo familiar (NUC-005).
        JefeNucleo jefe5 = new JefeNucleo("Jorge Díaz", "75050512345", "Avenida 9 #12");
        NucleoFamiliar nucleo5 = new NucleoFamiliar("Avenida 9 #12", "NUC-005", jefe5);
        nucleo5.agregarMujer(new Mujer(carmen, 38));
        registrarNucleo(nucleo5);

        PacienteControlado andres = new PacienteControlado("Andrés Molina", "88090990123", "Calle 14 #18", "Epilepsia");
        registrarPaciente(andres);
        Tarjeton tarjetonAndres = new Tarjeton("Andrés Molina", "Calle 14 #18",LocalDate.now().minusMonths(8), LocalDate.now().plusMonths(4), andres);
        tarjetonAndres.agregarMedicamento(new DetalleTarjeton(carbamazepina, 20));
        tarjetonAndres.desactivar();
        andres.agregarTarjeton(tarjetonAndres);

        Paciente elena = new Paciente("Elena Cruz", "89101001234", "Calle 3 #33");
        registrarPaciente(elena);
        Paciente javier = new Paciente("Javier Mena", "90111112345", "Calle 6 #66");
        registrarPaciente(javier);

        registrarMedico(medico);
        Medico medicaRamirez = new Medico("Dra. Ramírez", "MED-002");
        Medico medicoFernandez = new Medico("Dr. Fernández", "MED-003");
        Medico medicaCastillo = new Medico("Dra. Castillo", "MED-004");
        Medico medicoNavarro = new Medico("Dr. Navarro", "MED-005");
        Medico medicaPena = new Medico("Dra. Peña", "MED-006");
        registrarMedico(medicaRamirez);
        registrarMedico(medicoFernandez);
        registrarMedico(medicaCastillo);
        registrarMedico(medicoNavarro);
        registrarMedico(medicaPena);

        ArrayList<DetalleVenta> detallesElena = new ArrayList<DetalleVenta>();
        detallesElena.add(new DetalleVenta(dipirona, 3));
        realizarVentaLiberada(elena, detallesElena);

        Receta recetaCipro = new Receta(LocalDate.now(), LocalDate.now().minusDays(4), medicaRamirez);
        recetaCipro.agregarMedicamento(new DetalleReceta(ciprofloxacino, 2));
        realizarVentaPrescripcion(recetaCipro, javier);

        ArrayList<DetalleVenta> detallesCarmen = new ArrayList<DetalleVenta>();
        detallesCarmen.add(new DetalleVenta(diazepam, 1));
        realizarVentaTarjeton(tarjetonCarmen, detallesCarmen);

        JefeNucleo jefe2 = new JefeNucleo("Marta León", "79121223456", "Calle 20 #20");
        NucleoFamiliar nucleo2 = new NucleoFamiliar("Calle 20 #20", "NUC-002", jefe2);
        agregarBeneficiaria(nucleo2, "Sofía León", "99120334567", "Calle 20 #20", 30);
        agregarBeneficiaria(nucleo2, "Beatriz León", "00120445678", "Calle 20 #20", 48);
        registrarNucleo(nucleo2);

        JefeNucleo jefe3 = new JefeNucleo("Pedro Vargas", "77110556789", "Calle 30 #30");
        NucleoFamiliar nucleo3 = new NucleoFamiliar("Calle 30 #30", "NUC-003", jefe3);
        agregarBeneficiaria(nucleo3, "Teresa Vargas", "97110667890", "Calle 30 #30", 50);
        registrarNucleo(nucleo3);

        JefeNucleo jefe4 = new JefeNucleo("Lucía Ortega", "76071778901", "Avenida 5 #55");
        NucleoFamiliar nucleo4 = new NucleoFamiliar("Avenida 5 #55", "NUC-004", jefe4);
        agregarBeneficiaria(nucleo4, "Paula Ortega", "96120889012", "Avenida 5 #55", 22);
        agregarBeneficiaria(nucleo4, "Sandra Ortega", "95120990123", "Avenida 5 #55", 35);
        agregarBeneficiaria(nucleo4, "Ruth Ortega", "94121001234", "Avenida 5 #55", 41);
        registrarNucleo(nucleo4);
    }

}