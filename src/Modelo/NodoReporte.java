/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author USUARIO
 */
public class NodoReporte {

    public Object[] filaDatos;      // Guarda la fila completa de datos traída de PostgreSQL
    public NodoReporte siguiente;   // Enlace al siguiente nodo (vagón)

    public NodoReporte(Object[] filaDatos) {
        this.filaDatos = filaDatos;
        this.siguiente = null;      // Nace suelto, sin enganchar
    }
}
