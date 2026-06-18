package com.boolesoftware.webservice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import com.boolesoftware.DTO.UsuarioPagSeguroDto;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;

@ApplicationScoped
public class WebServiceResource {

    @Inject
    AgroalDataSource dataSource;

    public int verificarChave(String chave){

        String sql = "select * from chaves where chave_md5 = ?";

        try {
            Connection conn = dataSource.getConnection();

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                pstm.setString(1, chave);
                ResultSet result = pstm.executeQuery();
    
                if(result.next()){
                    return result.getInt("status");
                } else {
                    return -1;
                }
            } catch(SQLException e){
                return -1;
            } finally {
                conn.close();
            }
        } catch(Exception e){
            return -1;
        }
        
    }

    public boolean verificarCliente(String chave, int codCliente){

        String sql = "select * from chaves where chave_md5 = ?";

        try {
            Connection conn = dataSource.getConnection();

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                pstm.setString(1, chave);
                ResultSet result = pstm.executeQuery();
    
                if(result.next()){
                    if(result.getInt("codigo_cliente") == codCliente){
                        return true;
                    } 
                }

                return false;
            } catch(SQLException e){
                return false; 
            } finally {
                conn.close();
            }
        } catch(Exception e){
            return false;
        }
        
    }

    public boolean atualizarStatus(String chave, int status){
        String sql = "update chaves set status = ?, data_ult_atualizacao = now() where chave_md5 = ?";
        try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);

ALTERAR AQUI   =====> verificar se eo campo reinst_chave está com 1
//======================================================================================================
                //--- se o campo reinst_chave == 1){  <<---  Carlos A.Rabelo
               
                chaves.reinst_chave = 0;
                pstm.setInt(0,status);                         //--- reinicia a chave para ser reinstalada
                retorna;
                }else{
//=======================================================================================================
                pstm.setInt(1, status);
                pstm.setString(2, chave);
    
                if(pstm.execute())
                	conn.commit();
                
                return true;

            } catch(SQLException e){
                conn.rollback();
                return false;
            } finally {
                conn.close();
            }

        } catch(Exception e){
            return false;
        }
    }

    public int inserirCliente(String nome, String endereco, String telefone, String contato, int status, String email){
        String sql = "insert into clientes (nome, endereco, telefone, contato, ";
        sql += "status, email, data_cadastro) values (?,?,?,?,?,?,now())";
        
        int id = 0;
        
        try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                pstm.setString(1, nome);
                pstm.setString(2, endereco);
                pstm.setString(3, telefone);
                pstm.setString(4, contato);
                pstm.setInt(5, status);
                pstm.setString(6, email);
                               
                if(pstm.execute())
                	conn.commit();
                
                PreparedStatement pstm2 = conn.prepareStatement("select last_insert_id() as last_id");
                ResultSet result = pstm2.executeQuery();	
                
                if(result.next())
                	id = result.getInt("last_id");
                
            } catch(SQLException e){
            	e.printStackTrace();
                conn.rollback();
            } finally {
                conn.close();
            }

        } catch(Exception e){
        	e.printStackTrace();
        }
        
		return id;
    }
    
    public void inserirChave(String chave, int status, int codigo_cliente, int codigo_programa, String obs) {
    	String sql = "insert into chaves (chave, chave_md5, status, codigo_cliente,"
    			+ "codigo_programa, obs, data_criacao) values (?,md5('"+chave+"'),?,?,?,?, now())";
    	    	
    	try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                pstm.setString(1, chave);
                pstm.setInt(2, status);
                pstm.setInt(3, codigo_cliente);
                pstm.setInt(4, codigo_programa);
                pstm.setString(5, obs);
                
                if(pstm.execute())
                	conn.commit();
                
            } catch(SQLException e){
            	e.printStackTrace();
                conn.rollback();
            } finally {
                conn.close();
            }

        } catch(Exception e){
        	e.printStackTrace();
        }

    }
    
    public String getChaveVirgem() {
    	String sql = "select * from chaves_virgens where usada = false limit 1";
    	String sql2 = "update chaves_virgens set usada = true where num_chave = ?";
    	
    	String chave = "";
    	int id = 0;
    	
    	try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                ResultSet result = pstm.executeQuery();
                
                if(result.next()) {
	                id = result.getInt("num_chave");
	                chave = result.getString("chave_virgem");
	                
	                PreparedStatement pstm2 = conn.prepareStatement(sql2);
	                pstm2.setInt(1, id);
	                
	                if(pstm2.execute()) {
	                	conn.commit();
	                }
                }
                
            } catch(SQLException e){
            	e.printStackTrace();
                conn.rollback();
            } finally {
                conn.close();
            }

        } catch(Exception e){
        	e.printStackTrace();
        }
    	
    	return chave;
    }
    
    public void inserirUsuarioPagSeguro(UsuarioPagSeguroDto usuario){
        String sql = "insert into usuarios_pagseguro (VendedorEmail, TransacaoID, Referencia, Extras, ";
        sql += "TipoFrete, ValorFrete, Anotacao, DataTransacao, TipoPagamento, StatusTransacao, CliNome, ";
        sql += "CliEmail, CliEndereco, CliNumero, CliComplemento, CliBairro, CliCidade, CliEstado, CliCEP, ";
        sql += "CliTelefone, ProdID_x, ProdDescricao_x, ProdValor_x, ProdQuantidade_x, ProdFrete_x, NumItens) values ";
        sql += "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            try {
                PreparedStatement pstm = conn.prepareStatement(sql);
                pstm.setString(1, usuario.getVendedorEmail());
                pstm.setString(2, usuario.getTransacaoID());
                pstm.setString(3, usuario.getReferencia());
                pstm.setDouble(4, usuario.getExtras());
                pstm.setString(5, usuario.getTipoFrete());
                pstm.setDouble(6, usuario.getValorFrete());
                pstm.setString(7, usuario.getAnotacao());
                pstm.setDate(8, usuario.getDataTransacao());
                pstm.setString(9, usuario.getTipoPagamento());
                pstm.setString(10, usuario.getStatusTransacao());
                pstm.setString(11, usuario.getCliNome());
                pstm.setString(12, usuario.getCliEmail());
                pstm.setString(13, usuario.getCliEndereco());
                pstm.setString(14, usuario.getCliNumero());
                pstm.setString(15, usuario.getCliComplemento());
                pstm.setString(16, usuario.getCliBairro());
                pstm.setString(17, usuario.getCliCidade());
                pstm.setString(18, usuario.getCliEstado());
                pstm.setString(19, usuario.getCliCEP());
                pstm.setString(20, usuario.getCliTelefone());
                pstm.setString(21, usuario.getProdID_x());
                pstm.setString(22, usuario.getProdDescricao_x());
                pstm.setDouble(23, usuario.getProdValor_x());
                pstm.setInt(24, usuario.getProdQuantidade_x());
                pstm.setDouble(25, usuario.getProdFrete_x());
                pstm.setInt(26, usuario.getNumItens());
                               
                if(pstm.execute())
                	conn.commit();
                
            } catch(SQLException e){
            	e.printStackTrace();
                conn.rollback();
            } finally {
                conn.close();
            }

        } catch(Exception e){
        	e.printStackTrace();
        }
    }

}