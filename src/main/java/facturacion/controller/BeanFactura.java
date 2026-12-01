package facturacion.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.model.SelectItem;
import jakarta.inject.Named;

import facturacion.model.entities.Cliente;
import facturacion.model.entities.FacturaCab;
import facturacion.model.entities.FacturaDet;
import facturacion.model.entities.Producto;
import facturacion.model.manager.ManagerFacturacion;
import java.io.Serializable;

/**
 * ManagedBean JSF para el manejo de la facturacion.
 * @author mrea
 *
 */
@Named
@SessionScoped
public class BeanFactura implements Serializable {
	private static final long serialVersionUID = 1L;
	private String cedulaCliente;
	@EJB
	private ManagerFacturacion managerFacturacion;
	private Integer codigoProducto;
	private Integer cantidadProducto;
	private FacturaCab facturaCabTmp;
	private boolean facturaCabTmpGuardada;
	
	public BeanFactura() {
		
	}

	/**
	 * Action para la creacion de una factura temporal en memoria.
	 * Hace uso del componente {@link facturacion.model.manager.ManagerFacturacion ManagerFacturacion} de la capa model.
	 * @return outcome para la navegacion.
	 */
	public String crearNuevaFactura(){
		facturaCabTmp=managerFacturacion.crearFacturaTmp();
		cedulaCliente=null;
		codigoProducto=0;
		cantidadProducto=0;
		facturaCabTmpGuardada=false;
		return "";
	}
	private boolean verificarFacturaBloqueada(){
		if(facturaCabTmpGuardada){
			JSFUtil.crearMensajeWARN("La factura ya fue guardada.");
			return true;
		}
		return false;
	}

	/**
	 * Action para asignar un cliente a la factura temporal actual.
	 * Hace uso del componente {@link facturacion.model.manager.ManagerFacturacion ManagerFacturacion} de la capa model.
	 */
	public void asignarCliente(){
		if(verificarFacturaBloqueada()){
			if(facturaCabTmp!=null && facturaCabTmp.getCliente()!=null){
				cedulaCliente=facturaCabTmp.getCliente().getCedulaCliente();
			}
			return;
		}
		try {
			managerFacturacion.asignarClienteFacturaTmp(facturaCabTmp,cedulaCliente);
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
	}
	
	public void verificarExistencia(){
		try {
			if(managerFacturacion.obtenerExistencia(codigoProducto)==0)
				JSFUtil.crearMensajeERROR("No hay existencia");
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
			e.printStackTrace();
		}
	}
	
	/**
	 * Action que adiciona un item a una factura temporal.
	 * Hace uso del componente {@link model.manager.ManagerFacturacion ManagerFacturacion} de la capa model.
	 * @return
	 */
	public String insertarDetalle(){
		if(verificarFacturaBloqueada()){
			return "";
		}
		try {
			managerFacturacion.agregarDetalleFacturaTmp(facturaCabTmp,codigoProducto, cantidadProducto);
			codigoProducto=0;
			cantidadProducto=0;
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}		
		return "";
	}

	/**
	 * Elimina un producto del detalle de la factura temporal y recalcula totales.
	 * @param detalle Item detalle a eliminar.
	 */
	public void eliminarDetalle(FacturaDet detalle){
		if(verificarFacturaBloqueada()){
			return;
		}
		try {
			managerFacturacion.eliminarDetalleFacturaTmp(facturaCabTmp, detalle);
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
	}

	/**
	 * Actualiza la cantidad ingresada manualmente en un detalle y recalcula totales.
	 * @param detalle Item detalle modificado.
	 */
	public void actualizarDetalle(FacturaDet detalle){
		if(verificarFacturaBloqueada()){
			return;
		}
		if(detalle==null){
			return;
		}
		Integer nuevaCantidad=detalle.getCantidad();
		if(nuevaCantidad==null || nuevaCantidad.intValue()<=0){
			nuevaCantidad=1;
			JSFUtil.crearMensajeWARN("La cantidad debe ser al menos 1.");
		}
		try {
			managerFacturacion.actualizarCantidadDetalleFacturaTmp(facturaCabTmp, detalle, nuevaCantidad);
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
	}

	/**
	 * Incrementa en 1 la cantidad de un detalle de la factura temporal.
	 * @param detalle Item detalle a incrementar.
	 */
	public void aumentarCantidad(FacturaDet detalle){
		if(verificarFacturaBloqueada() || detalle==null){
			return;
		}
		int actual=(detalle.getCantidad()!=null)?detalle.getCantidad().intValue():0;
		try {
			managerFacturacion.actualizarCantidadDetalleFacturaTmp(facturaCabTmp, detalle, actual+1);
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
	}

	/**
	 * Disminuye en 1 la cantidad de un detalle de la factura temporal (minimo 1).
	 * @param detalle Item detalle a disminuir.
	 */
	public void disminuirCantidad(FacturaDet detalle){
		if(verificarFacturaBloqueada() || detalle==null){
			return;
		}
		int actual=(detalle.getCantidad()!=null)?detalle.getCantidad().intValue():1;
		if(actual<=1){
			JSFUtil.crearMensajeWARN("La cantidad minima es 1. Use eliminar para quitar el producto.");
			return;
		}
		try {
			managerFacturacion.actualizarCantidadDetalleFacturaTmp(facturaCabTmp, detalle, actual-1);
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
	}
	
	/**
	 * Action que almacena en la base de datos una factura temporal creada en memoria.
	 * Hace uso del componente {@link facturacion.model.manager.ManagerFacturacion ManagerFacturacion} de la capa model.
	 * @return outcome para la navegacion.
	 */
	public String guardarFactura(){
		if(facturaCabTmpGuardada==true){
			JSFUtil.crearMensajeWARN("La factura ya fue guardada.");
			return "";
		}
		try {
			managerFacturacion.guardarFacturaTemporal(facturaCabTmp);
			facturaCabTmpGuardada=true;
		} catch (Exception e) {
			JSFUtil.crearMensajeERROR(e.getMessage());
		}
		
		return "";
	}
	
	public String getCedulaCliente() {
		return cedulaCliente;
	}

	public void setCedulaCliente(String cedulaCliente) {
		this.cedulaCliente = cedulaCliente;
	}

	public Integer getCodigoProducto() {
		return codigoProducto;
	}

	public void setCodigoProducto(Integer codigoProducto) {
		this.codigoProducto = codigoProducto;
	}

	public Integer getCantidadProducto() {
		return cantidadProducto;
	}

	public void setCantidadProducto(Integer cantidadProducto) {
		this.cantidadProducto = cantidadProducto;
	}

	/**
	 * Devuelve un listado de componentes SelectItem a partir
	 * de un listado de {@link facturacion.model.dao.entities.Cliente Cliente}.
	 * @return listado de SelectItems de clientes.
	 */
	public List<SelectItem> getListaClientesSI(){
		List<SelectItem> listadoSI=new ArrayList<SelectItem>();
		List<Cliente> listadoClientes=managerFacturacion.findAllClientes();
		
		for(Cliente c:listadoClientes){
			SelectItem item=new SelectItem(c.getCedulaCliente(), 
					 c.getApellidos()+" "+c.getNombres());
			listadoSI.add(item);
		}
		return listadoSI;
	}
	/**
	 * Devuelve un listado de componentes SelectItem a partir
	 * de un listado de {@link facturacion.model.dao.entities.Producto Producto}.
	 * 
	 * @return listado de SelectItems de productos.
	 */
	public List<SelectItem> getListaProductosSI(){
		List<SelectItem> listadoSI=new ArrayList<SelectItem>();
		List<Producto> listadoProductos=managerFacturacion.findAllProductos();
		
		for(Producto p:listadoProductos){
			SelectItem item=new SelectItem(p.getCodigoProducto(), 
					                   p.getNombre());
			listadoSI.add(item);
		}
		return listadoSI;
	}

	public FacturaCab getFacturaCabTmp() {
		return facturaCabTmp;
	}

	public void setFacturaCabTmp(FacturaCab facturaCabTmp) {
		this.facturaCabTmp = facturaCabTmp;
	}
	
	public List<FacturaCab> getListaFacturasCab(){
		List<FacturaCab> listadoFacturas=managerFacturacion.findAllFacturaCab();
		return listadoFacturas;
	}

	public boolean isFacturaCabTmpGuardada() {
		return facturaCabTmpGuardada;
	}

	public void setFacturaCabTmpGuardada(boolean facturaCabTmpGuardada) {
		this.facturaCabTmpGuardada = facturaCabTmpGuardada;
	}
	
}
