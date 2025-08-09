/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.crudequipo;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;

/**
 * FXML Controller class
 *
 * @author anami
 */
public class FXMLPrincipalController implements Initializable {
@FXML
private ComboBox<String> cbsexo = new ComboBox<>();
private File selectedFile;
@FXML
private TextField txtnombreImagen;
@FXML
private ImageView vistaImage; 
@FXML
private TextField txtnombres;
@FXML
private TextField txtapellidos;
@FXML
private TextField txtedad;
@FXML
private DatePicker datenacimiento;
@FXML
private TableView<Object[]> tbUsuarios;
@FXML
private TextField txtid;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        //Clases.Coneccion objetoConexion = new Clases.Coneccion();
        //objetoConexion.estableceConexion();
        
        Clases.CUsuarios objeCUsuarios = new Clases.CUsuarios();
        objeCUsuarios.MostrarSexoCombo(cbsexo);
        objeCUsuarios.MostrarUsuarios(tbUsuarios);
        
        txtid.setDisable(true);
        txtnombreImagen.setDisable(true);
        
    }    
    
@FXML
private void AbrirVentana (ActionEvent event){
    
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("SELECCIONAR IMAGEN");
    fileChooser.getExtensionFilters().addAll(
             new FileChooser.ExtensionFilter("Image Files", "*.png","*.jpg","*.gif")
    );
    
    selectedFile = fileChooser.showOpenDialog(null);
    
    if (selectedFile!= null) {
        
        txtnombreImagen.setText("Imagen seleccionada: "+selectedFile.getName());
        
        try {
            Image image = new Image(selectedFile.toURI().toString());
            vistaImage.setImage(image);
        } catch (Exception e) {
            txtnombreImagen.setText("Error al cargar imagen");
        } 
    }
    else{
        txtnombreImagen.setText("Error al seleccionar imagen");
    }
}
@FXML
private void GuardarUsuario(ActionEvent event){
    
    Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
    objetoUsuarios.AgregarUsuario(txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
    tbUsuarios.getColumns().clear();
    tbUsuarios.getItems().clear();
    objetoUsuarios.MostrarUsuarios(tbUsuarios);
    objetoUsuarios.Limpiarcampos(txtid, txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
}

@FXML
private void seleccionarUsuario(MouseEvent event){
    
    Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
    objetoUsuarios.SeleccionarUsuario(tbUsuarios, txtid, txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, vistaImage, selectedFile);
    
    
}
@FXML
private void modificararUsuario(ActionEvent event){
    
    Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
    objetoUsuarios.ModificarUsuario(txtid, txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
    tbUsuarios.getColumns().clear();
    tbUsuarios.getItems().clear();
    objetoUsuarios.MostrarUsuarios(tbUsuarios);
    objetoUsuarios.Limpiarcampos(txtid, txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
}

@FXML
private void eliminararUsuario(ActionEvent event){
    
    Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
    objetoUsuarios.EliminarUsuario(txtid);
    tbUsuarios.getColumns().clear();
    tbUsuarios.getItems().clear();
    objetoUsuarios.MostrarUsuarios(tbUsuarios);
    objetoUsuarios.Limpiarcampos(txtid, txtnombres, txtapellidos, cbsexo, txtedad, datenacimiento, selectedFile);
    
}


}




















