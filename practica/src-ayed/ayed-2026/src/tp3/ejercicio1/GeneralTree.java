package tp3.ejercicio1;

import java.util.LinkedList;
import java.util.List;

public class GeneralTree<T>{

	private T data;
	private List<GeneralTree<T>> children = new LinkedList<GeneralTree<T>>(); 

	public GeneralTree() {
		
	}
	public GeneralTree(T data) {
		this.data = data;
	}

	public GeneralTree(T data, List<GeneralTree<T>> children) {
		this(data);
		this.children = children;
	}	
	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public List<GeneralTree<T>> getChildren() {
		return this.children;
	}
	
	public void setChildren(List<GeneralTree<T>> children) {
		if (children != null)
			this.children = children;
	}
	
	public void addChild(GeneralTree<T> child) {
		this.getChildren().add(child);
	}

	public boolean isLeaf() {
		return !this.hasChildren();
	}
	
	public boolean hasChildren() {
		return !this.children.isEmpty();
	}
	
	public boolean isEmpty() {
		return this.data == null && !this.hasChildren();
	}

	public void removeChild(GeneralTree<T> child) {
		if (this.hasChildren())
			children.remove(child);
	}
	
	public int altura() {	
		if (this.isEmpty()) {
	        return -1;
	    }
		if( this.isLeaf())	{
			return 0;
		}else {
			int maxAlt = 0; //aca guardo la altura maxima
			List<GeneralTree<T>> children = this.getChildren();
			for (GeneralTree<T> child : children) {
				int altHijo = child.altura();
				if(altHijo > maxAlt) maxAlt = altHijo;
			}
			return 1+maxAlt;
		}
			
	}
	
	public int nivel(T dato){
		return 0;
	  }

	public int ancho(){
		
		return 0;
	}
	
	public boolean esAncestro(T a, T b) {
		buscar(a);//para encontrar el subárbol cuya raíz tiene el valor a.
		if (a ==null) 
			return false;
		else {
			
		}
	}
	
	public GeneralTree<T> buscar(T a) {
		if (this.getData().equals(a))
			return this;
		else {
			List<GeneralTree<T>> children = this.getChildren();
			for (GeneralTree<T> child : children) {
				GeneralTree<T> nodoeEncontrado = child.buscar(a); // Llamada recursiva
				if (nodoeEncontrado != null)
					return nodoeEncontrado;
					
			}
		} return null;
	}
	
}