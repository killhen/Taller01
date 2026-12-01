package facturacion.controller;

import java.util.List;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import facturacion.model.entities.Parametro;
import facturacion.model.manager.ManagerFacturacion;
import java.io.Serializable;

/**
 * ManagedBean JSF para el manejo de parametros.
 * @author mrea
 *
 */
@Named
@SessionScoped
public class BeanParametro implements Serializable {
	private static final long serialVersionUID = 1L;
	@EJB
	private ManagerFacturacion mFacturacion;
	
	public List<Parametro> getListaParametros(){
		return mFacturacion.findAllParametros();
	}
	
}
