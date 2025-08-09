/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
/**
 *
 * @author anami
 */
public class CUsuarios {
    //Llena un ComboBox con los valores de sexo disponibles desde la base de datos.
    public  void MostrarSexoCombo(ComboBox<String> comboSexo){
        Clases.Coneccion objetoConexion = new Clases.Coneccion();
        
        comboSexo.getItems().clear();
        
        comboSexo.setValue("Seleccione Sexo");
        
        String sql = "select * from sexo;";
        
        try {
            Statement st = objetoConexion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while (rs.next()) { 
                
                int idSexo = rs.getInt("id");
                String nombreSexo = rs.getString("sexo");
                
                comboSexo.getItems().add(nombreSexo);
                comboSexo.getProperties().put(nombreSexo,idSexo);
                
                
            }
        } catch (Exception e) {
            
            showAlert("ERROR", "Error al mostrar sexos"+e.toString());
        }
        finally{
            objetoConexion.cerrarConexion();
        }
    }// Agrega un nuevo usuario a la base de datos con los datos proporcionados.
    public void AgregarUsuario(TextField nombres, TextField apellidos, ComboBox<String> combosexo, TextField edad,
            DatePicker fnacimiento, File foto){
       
        Coneccion objetoConexion = new Coneccion();
        
        String consulta = "INSERT INTO usuarios (nombres,apellidos,fksexo,edad,fnacimiento,foto) VALUES (?,?,?,?,?,?);";
        
        try(FileInputStream fis = new FileInputStream(foto);
                CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta)){
            cs.setString(1,nombres.getText());
            cs.setString(2,apellidos.getText());
            //obtener id del sexo
            String nombresexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
            int idSexo = (int) combosexo.getProperties().get(nombresexoSeleccionado);
     
            cs.setInt(3, idSexo);
            
            cs.setInt(4,Integer.parseInt(edad.getText()));
            
            LocalDate fechaSeleccionada = fnacimiento.getValue();
            Date fechaSQL = Date.valueOf(fechaSeleccionada);
            cs.setDate(5, fechaSQL);
            
            cs.setBinaryStream(6, fis,(int) foto.length());
            
            cs.execute();
            
            showAlert("INFORMACION", "Se guardo correctamente");
            
        } catch (Exception e) {
            showAlert("INFORMACION","Error al guardar"+e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }
    //Muestra todos los usuarios en una TableView.
    public void MostrarUsuarios(TableView <Object[]> TablaTotalUsuarios){
        
        Clases.Coneccion objetoConeccion = new Clases.Coneccion();
        
        TableColumn <Object[],String> idColumn = new TableColumn<>("Id");
        
        TableColumn <Object[],String> nombresColumn = new TableColumn<>("Nombres");
        
        TableColumn <Object[],String> apellidosColumn = new TableColumn<>("Apellidos");
        
        TableColumn <Object[],String> sexoColumn = new TableColumn<>("Sexo");
        
        TableColumn <Object[],String> edadColumn = new TableColumn<>("Edad");
        
        TableColumn <Object[],String> fnacimientoColumn = new TableColumn<>("FNacimiento");
        
        TableColumn <Object[],String> fotoColumn = new TableColumn<>("Foto");
        
        
        //Construir tabla
        idColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[0].toString()));
        nombresColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[1].toString()));
        apellidosColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[2].toString()));
        sexoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[3].toString()));
        edadColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[4].toString()));
        fnacimientoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[5].toString()));
        fotoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[6].toString()));
        
        TablaTotalUsuarios.getColumns().addAll(idColumn,nombresColumn,apellidosColumn,sexoColumn,edadColumn,fnacimientoColumn,fotoColumn);
        
        String sql = "select usuarios.id,usuarios.nombres,usuarios.apellidos, sexo.sexo,usuarios.edad,usuarios.fnacimiento,usuarios.foto from usuarios inner join sexo on usuarios.fksexo = sexo.id;";
        
        try {
            
            Statement st = objetoConeccion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            
            while (rs.next()) {
                java.sql.Date FechaSQL = rs.getDate("fnacimiento");
                
                String nuevaFecha = (FechaSQL != null) ? sdf.format(FechaSQL):null;
                
                byte[] imageBytes = rs.getBytes("Foto");
                
                Image foto = null;
                
                if (imageBytes != null) {
                    
                    try {
                        foto = new Image(new ByteArrayInputStream(imageBytes));
                    } catch (Exception e) {
                        showAlert("ERROR","Error: "+e.toString());
                    }
                    
                }
                
                Object[] rowData = {
                    rs.getString("id"),
                    rs.getString("nombres"),
                    rs.getString("apellidos"),
                    rs.getString("sexo"),
                    rs.getString("edad"),
                    nuevaFecha,
                    foto
                };
               TablaTotalUsuarios.getItems().add(rowData);
            }
            
        } catch (Exception e) {
            showAlert("ERROR", "Error al guardad "+e.toString());
        } finally {
            objetoConeccion.cerrarConexion();
        }
    }
    // Llena los campos del formulario con los datos del usuario seleccionado en la tabla.
    public void SeleccionarUsuario(TableView<Object[]> TablaTotalUsuarios,TextField id, TextField nombres, 
            TextField apellidos, ComboBox<String> combosexo, TextField edad, DatePicker fnacimiento,ImageView vistaimagen, File foto){
        
        int fila = TablaTotalUsuarios.getSelectionModel().getSelectedIndex();
        
        if (fila>=0) {
            Object[] filaSeleccionada = TablaTotalUsuarios.getItems().get(fila);
            
            id.setText(filaSeleccionada[0].toString());
            nombres.setText(filaSeleccionada[1].toString());
            apellidos.setText(filaSeleccionada[2].toString());
            
            combosexo.getSelectionModel().select(filaSeleccionada[3].toString());
            
            edad.setText(filaSeleccionada[4].toString());
            
            String fechaString = filaSeleccionada[5].toString();
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate fechaLocalDate = LocalDate.parse(fechaString,formatter);
            
            fnacimiento.setValue(fechaLocalDate);
            
            Image imagen = (Image) filaSeleccionada[6];
            vistaimagen.setImage(imagen);
            
   
        }
    }
    //Modifica los datos de un usuario existente en la base de datos.
    public void ModificarUsuario(TextField id, TextField nombres, TextField apellidos, ComboBox<String> combosexo, 
            TextField edad, DatePicker fnacimiento, File foto){
        Coneccion objConeccion = new Coneccion();
        
        String consulta = "update usuarios set usuarios.nombres= ?,usuarios.apellidos= ?,usuarios.fksexo= ?,"
                + "usuarios.edad= ?,usuarios.fnacimiento= ?,usuarios.foto= ? where usuarios.id= ?";
        
        try {
             CallableStatement cs = objConeccion.estableceConexion().prepareCall(consulta);
             cs.setString(1,nombres.getText());
             cs.setString(2,apellidos.getText());
             
             String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
             
             int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);
             cs.setInt(3, idSexo);
             
             cs.setInt(4, Integer.parseInt(edad.getText()));
             
             LocalDate fechaSeleccionada = fnacimiento.getValue();
             Date fechaSQL = Date.valueOf(fechaSeleccionada);
             cs.setDate(5, fechaSQL);
             
             if (foto !=null) {
                 FileInputStream fis = new FileInputStream(foto);
                 cs.setBinaryStream(6, fis,(int) foto.length());    
            }
             else{
                 String obtenerImagenAcualSQL = "SELECT foto FROM usuarios WHERE id = ?;";
                 
                 try (PreparedStatement obtenerImagen = objConeccion.estableceConexion().prepareStatement(obtenerImagenAcualSQL)){
                     obtenerImagen.setInt(1, Integer.parseInt(id.getText()));
                     ResultSet rs = obtenerImagen.executeQuery();
                     
                     if (rs.next()) {
                         Blob blob = rs.getBlob("foto");
                         if (blob !=null) {
                             cs.setBlob(6, blob);
                         }
                         else{
                             cs.setNull(6, Types.BLOB);
                             
                         }
                     }
                 } 
             }
             cs.setInt(7, Integer.parseInt(id.getText()));
             cs.execute();
             showAlert("INFORMACION", "Se modifico ");
        } catch (Exception e) {
            showAlert("Error", "No se modifico "+e.toString());
        } finally {
            objConeccion.cerrarConexion();
        }
    }
    //Elimina un usuario de la base de datos por su ID.
    public void EliminarUsuario(TextField id){
        Coneccion objConeccion = new Coneccion();
        
        String consulta = "DELETE FROM usuarios WHERE usuarios.id=?";
        
        try {
            CallableStatement cs = objConeccion.estableceConexion().prepareCall(consulta);
            
            cs.setInt(1, Integer.parseInt(id.getText()));
            
            cs.execute();
            showAlert("INFORMACION", "Se elimino el registro");
        } catch (Exception e) {
            showAlert("ERROR", "No se elimino el registro"+e.toString());
        } finally {
            objConeccion.cerrarConexion();
        }
        
    }
    
    public void Limpiarcampos(TextField id, TextField nombres, TextField apellidos, ComboBox<String> combosexo,
            TextField edad, DatePicker fnacimiento, File foto){
       
       id.setText("");
       nombres.setText("");
       apellidos.setText("");
       edad.setText("");
       fnacimiento.setValue(LocalDate.now());
    }
    
    private void showAlert(String title, String content){
        Alert alert = new Alert (Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    
}
    
}
