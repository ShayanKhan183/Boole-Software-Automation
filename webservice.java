package ws;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import DAO.ChaveDAO;
import DAO.ClienteDAO;
import DAO.UsuarioPagSeguroDAO;
import DTO.ChaveDTO;
import DTO.UsuarioPagSeguroDTO;
import mail.SendEmail;

@Path("/webservice")
public class webservice {

	GsonBuilder b = new GsonBuilder();
	Gson gson = b.create();
	
	ChaveDAO chaveDao = new ChaveDAO();
	ClienteDAO clienteDao = new ClienteDAO();
	UsuarioPagSeguroDAO upsDao = new UsuarioPagSeguroDAO();
	
	SendEmail sendEmail = new SendEmail();
	
	@GET
	@Path("/teste")
	public Response getText() {
		return Response.ok("Hello World").build();
	}
		
	@GET
	@Produces(value=MediaType.APPLICATION_JSON)
	public Response processarMensagem2(
			@QueryParam("acao") int acao,
    		@QueryParam("codigo_cliente") int codigo_cliente,
    		@QueryParam("chave") String chave,
    		@QueryParam("novo_status") int novo_status) {
				
		ChaveDTO chaveDto = new ChaveDTO();
        chaveDto.setAcao(acao);
        chaveDto.setCodigo_cliente(codigo_cliente);
        chaveDto.setChave(chave);
        
        if((chaveDto.getChave() == null) || (chaveDto.getChave().isEmpty())){
            chaveDto.setCodigo_resposta(3);
            chaveDto.setMensagem("Chave invalida");
            return Response.ok(gson.toJson(chaveDto)).build();
        }
        
        if(chaveDto.getCodigo_cliente() == 0) {
        	chaveDto.setCodigo_resposta(6);
            chaveDto.setMensagem("Código do cliente inválido");
            return Response.ok(gson.toJson(chaveDto)).build();
        }

        switch (chaveDto.getAcao()) {
            case 1:
                chaveDto.setStatus(chaveDao.verificarChave(chaveDto.getChave()));

                if(chaveDto.getStatus() == -1){
                    chaveDto.setCodigo_resposta(5);
                    chaveDto.setMensagem("Chave não encontrada");
                } else if(!chaveDao.verificarChaveCliente(chaveDto.getChave(), chaveDto.getCodigo_cliente())){
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Esta chave nao pertence a este cliente");
                } else if(chaveDto.getStatus() == 0){
                    chaveDto.setCodigo_resposta(0);
                    chaveDto.setMensagem("Chave criada");
                } else if(chaveDto.getStatus() == 1){
                    chaveDto.setCodigo_resposta(4);
                    chaveDto.setMensagem("Chave instalada");
                } else if(chaveDto.getStatus() == 2){
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Chave desistalada");
                } else if(chaveDto.getStatus() == 3){
                    chaveDto.setCodigo_resposta(2);
                    chaveDto.setMensagem("Chave cancelada");
                }

                break;
            case 2:
                chaveDto.setStatus(chaveDao.verificarChave(chaveDto.getChave()));

                if(chaveDto.getStatus() == -1){
                    chaveDto.setCodigo_resposta(5);
                    chaveDto.setMensagem("Chave não encontrada");
                } else if(!chaveDao.verificarChaveCliente(chaveDto.getChave(), chaveDto.getCodigo_cliente())){
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Esta chave nao pertence a este cliente");
                } else if(chaveDao.atualizarStatus(chaveDto.getChave(), 1)){
                    chaveDto.setCodigo_resposta(4);
                    chaveDto.setMensagem("Chave instalada com sucesso");
                } else {
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Erro ao instalada chave. Entre em contato com o suporte tecnico");
                }
                break;
            case 3:
                chaveDto.setStatus(chaveDao.verificarChave(chaveDto.getChave()));

                if(chaveDto.getStatus() == -1){
                    chaveDto.setCodigo_resposta(5);
                    chaveDto.setMensagem("Chave não encontrada");
                } else if(!chaveDao.verificarChaveCliente(chaveDto.getChave(), chaveDto.getCodigo_cliente())){
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Esta chave nao pertence a este cliente");
                } else if(chaveDao.atualizarStatus(chaveDto.getChave(), novo_status)){
                    chaveDto.setCodigo_resposta(4);
                    chaveDto.setMensagem("Chave atualizada com sucesso");
                    chaveDto.setStatus(novo_status);
                } else {
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Erro ao atualizada chave. Entre em contato com o suporte tecnico");
                }
                
                break;

===============>>> ALTERAR AQUI case 4 desisntalar a chave
//======================================================================================================================
                case 4:   //<<--- Desinstalar a chave
                chaveDto.setStatus(chaveDao.verificarChave(chaveDto.getChave()));

                if(chaveDto.getStatus() == -1){
                    chaveDto.setCodigo_resposta(5);
                    chaveDto.setMensagem("Chave não encontrada");
                } else if(!chaveDao.verificarChaveCliente(chaveDto.getChave(), chaveDto.getCodigo_cliente())){
                    chaveDto.setCodigo_resposta(6);
                    chaveDto.setMensagem("Esta chave nao pertence a este cliente");
                  }else{
//==================================================================================================================
                 atualizarstatus(chave,0);    <<---- isso desinstala a chave
               }
               break;
    
            default:{
                chaveDto.setCodigo_resposta(6);
                chaveDto.setMensagem("Acao invalida");
                break;
            }
        }

        return Response.ok(gson.toJson(chaveDto)).build();
	}
	
	@POST
    @Path("/notificacoes")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(value=MediaType.TEXT_PLAIN)
    public Response notificacoes(
    		@FormParam("VendedorEmail") String VendedorEmail,
    		@FormParam("TransacaoID") String TransacaoID,
    		@FormParam("Referencia") String Referencia,
    		@FormParam("Extras") String Extras,
    		@FormParam("TipoFrete") String TipoFrete,
    		@FormParam("ValorFrete") String ValorFrete,
    		@FormParam("Anotacao") String Anotacao,
    		@FormParam("DataTransacao") String DataTransacao,
    		@FormParam("TipoPagamento") String TipoPagamento,
    		@FormParam("StatusTransacao") String StatusTransacao,
    		@FormParam("CliNome") String CliNome,
    		@FormParam("CliEmail") String CliEmail,
    		@FormParam("CliEndereco") String CliEndereco,
    		@FormParam("CliNumero") String CliNumero,
    		@FormParam("CliComplemento") String CliComplemento,
    		@FormParam("CliBairro") String CliBairro,
    		@FormParam("CliCidade") String CliCidade,
    		@FormParam("CliEstado") String CliEstado,
    		@FormParam("CliCEP") String CliCEP,
    		@FormParam("CliTelefone") String CliTelefone,
    		@FormParam("ProdID_x") String ProdID_x,
    		@FormParam("ProdDescricao_x") String ProdDescricao_x,
    		@FormParam("ProdValor_x") String ProdValor_x,
    		@FormParam("ProdQuantidade_x") int ProdQuantidade_x,
    		@FormParam("ProdFrete_x") String ProdFrete_x,
    		@FormParam("NumItens") String NumItens) {
    	
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    	SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    	
    	UsuarioPagSeguroDTO usuario = new UsuarioPagSeguroDTO();
    	usuario.setVendedorEmail(VendedorEmail);
    	usuario.setTransacaoID(TransacaoID);
    	usuario.setReferencia(Referencia);
    	
    	try {
    		usuario.setExtras(Double.parseDouble(Extras));
    	} catch(Exception e) {
    		usuario.setExtras(0.00);
    	}
    	
    	usuario.setTipoFrete(TipoFrete);
    	try {
    		usuario.setValorFrete(Double.parseDouble(ValorFrete));
    	}catch(Exception e) {
    		usuario.setValorFrete(0.00);
    	}
    	
    	usuario.setAnotacao(Anotacao);
    	usuario.setTipoPagamento(TipoPagamento);
    	usuario.setStatusTransacao(StatusTransacao);
    	usuario.setCliNome(CliNome);
    	usuario.setCliEmail(CliEmail);
    	usuario.setCliEndereco(CliEndereco);
    	usuario.setCliNumero(CliNumero);
    	usuario.setCliComplemento(CliComplemento);
    	usuario.setCliBairro(CliBairro);
    	usuario.setCliCidade(CliCidade);
    	usuario.setCliEstado(CliEstado);
    	usuario.setCliCEP(CliCEP);
    	usuario.setCliTelefone(CliTelefone);
    	usuario.setProdID_x(ProdID_x);
    	usuario.setProdDescricao_x(ProdDescricao_x);
    	usuario.setProdQuantidade_x(ProdQuantidade_x);
    	
    	try {
    		usuario.setProdFrete_x(Double.parseDouble(ProdFrete_x));
    	}catch(Exception e) {
    		usuario.setProdFrete_x(0.00);
    	}
    	
    	try {
    		usuario.setNumItens(Integer.parseInt(NumItens));
    	}catch(Exception e) {
    		usuario.setNumItens(0);
    	}
    	
    	try {
    		usuario.setProdValor_x(Double.parseDouble(ProdValor_x));
    	}catch(Exception e) {
    		usuario.setProdValor_x(0.00);
    	}
    	
    	try {
			usuario.setDataTransacao(new java.sql.Timestamp(sdf.parse(DataTransacao).getTime()));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			//e.printStackTrace();
			try {
				String data = DataTransacao.split("T")[0];
				String hora = DataTransacao.split("T")[1];
				hora = hora.split("\\.")[0];
				usuario.setDataTransacao(new java.sql.Timestamp(sdf2.parse(data+" "+hora).getTime()));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
    	
    	if(processaPagSeguro(usuario)) {
    		return Response.ok().build();
    	} else {
    		return Response.status(Response.Status.FORBIDDEN).build();
    	}
    	
    }
	
	@GET
    @Path("/notificacoes")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(value=MediaType.TEXT_PLAIN)
    public Response notificacoes2(
    		@QueryParam("VendedorEmail") String VendedorEmail,
    		@QueryParam("TransacaoID[0]") String TransacaoID,
    		@QueryParam("Referencia[0]") String Referencia,
    		@QueryParam("Extras[0]") String Extras,
    		@QueryParam("TipoFrete[0]") String TipoFrete,
    		@QueryParam("ValorFrete[0]") String ValorFrete,
    		@QueryParam("Anotacao[0]") String Anotacao,
    		@QueryParam("DataTransacao[0]") String DataTransacao,
    		@QueryParam("TipoPagamento[0]") String TipoPagamento,
    		@QueryParam("StatusTransacao[0]") String StatusTransacao,
    		@QueryParam("CliNome[0]") String CliNome,
    		@QueryParam("CliEmail[0]") String CliEmail,
    		@QueryParam("CliEndereco[0]") String CliEndereco,
    		@QueryParam("CliNumero[0]") String CliNumero,
    		@QueryParam("CliComplemento[0]") String CliComplemento,
    		@QueryParam("CliBairro[0]") String CliBairro,
    		@QueryParam("CliCidade[0]") String CliCidade,
    		@QueryParam("CliEstado[0]") String CliEstado,
    		@QueryParam("CliCEP[0]") String CliCEP,
    		@QueryParam("cliTelefone") String CliTelefone,
    		@QueryParam("ProdID_x[0]") String ProdID_x,
    		@QueryParam("ProdDescricao_x[0]") String ProdDescricao_x,
    		@QueryParam("ProdValor_x[0]") String ProdValor_x,
    		@QueryParam("ProdQuantidade_x[0]") int ProdQuantidade_x,
    		@QueryParam("ProdFrete_x[0]") String ProdFrete_x,
    		@QueryParam("NumItens[0]") String NumItens) {
    	
    	SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    	SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    	
    	UsuarioPagSeguroDTO usuario = new UsuarioPagSeguroDTO();
    	usuario.setVendedorEmail(VendedorEmail);
    	usuario.setTransacaoID(TransacaoID);
    	usuario.setReferencia(Referencia);
    	
    	try {
    		usuario.setExtras(Double.parseDouble(Extras));
    	} catch(Exception e) {
    		usuario.setExtras(0.00);
    	}
    	
    	usuario.setTipoFrete(TipoFrete);
    	try {
    		usuario.setValorFrete(Double.parseDouble(ValorFrete));
    	}catch(Exception e) {
    		usuario.setValorFrete(0.00);
    	}
    	
    	usuario.setAnotacao(Anotacao);
    	usuario.setTipoPagamento(TipoPagamento);
    	usuario.setStatusTransacao(StatusTransacao);
    	usuario.setCliNome(CliNome);
    	usuario.setCliEmail(CliEmail);
    	usuario.setCliEndereco(CliEndereco);
    	usuario.setCliNumero(CliNumero);
    	usuario.setCliComplemento(CliComplemento);
    	usuario.setCliBairro(CliBairro);
    	usuario.setCliCidade(CliCidade);
    	usuario.setCliEstado(CliEstado);
    	usuario.setCliCEP(CliCEP);
    	usuario.setCliTelefone(CliTelefone);
    	usuario.setProdID_x(ProdID_x);
    	usuario.setProdDescricao_x(ProdDescricao_x);
    	usuario.setProdQuantidade_x(ProdQuantidade_x);
    	
    	try {
    		usuario.setProdFrete_x(Double.parseDouble(ProdFrete_x));
    	}catch(Exception e) {
    		usuario.setProdFrete_x(0.00);
    	}
    	
    	try {
    		usuario.setNumItens(Integer.parseInt(NumItens));
    	}catch(Exception e) {
    		usuario.setNumItens(0);
    	}
    	
    	try {
    		usuario.setProdValor_x(Double.parseDouble(ProdValor_x));
    	}catch(Exception e) {
    		usuario.setProdValor_x(0.00);
    	}
    	
    	try {
			usuario.setDataTransacao(new java.sql.Timestamp(sdf.parse(DataTransacao).getTime()));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			//e.printStackTrace();
			try {
				String data = DataTransacao.split("T")[0];
				String hora = DataTransacao.split("T")[1];
				hora = hora.split("\\.")[0];
				usuario.setDataTransacao(new java.sql.Timestamp(sdf2.parse(data+" "+hora).getTime()));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		}
    	
    	if(processaPagSeguro(usuario)) {
    		return Response.ok().build();
    	} else {
    		return Response.status(Response.Status.FORBIDDEN).build();
    	}
    	
    }
	
	private boolean processaPagSeguro(UsuarioPagSeguroDTO usuario) {
		
		System.out.println(usuario.toString());
		
		if(!upsDao.inserirUsuarioPagSeguro(usuario)) {
			return false;
		} else {
			int idCliente = clienteDao.inserirCliente(usuario.getTransacaoID(), usuario.getCliNome(), usuario.getCliEndereco(), usuario.getCliTelefone(), usuario.getCliNome(), 0, usuario.getCliEmail());
	    	
	    	if(idCliente != 0) {
	    		String chaveVirgem = chaveDao.getChaveVirgem();
	        	if(chaveVirgem != null) {
	        		chaveDao.inserirChave(chaveVirgem, 1, idCliente, 1, "", usuario.getTransacaoID());
	        		String link = "https://boolesoftware.com.br/Download/EstWin50Basico.zip";
					
					if(usuario.getProdDescricao_x().toLowerCase().contains("intermediário")) {
						link = "https://boolesoftware.com.br/Download/EstWin50intermediario.zip";
					}
					
					if(usuario.getProdDescricao_x().toLowerCase().contains("avançado")) {
						link = "https://boolesoftware.com.br/Download/EstWin50avancado.zip";
					}
					
					sendEmail.enviarEmail(usuario.getCliEmail(), link, chaveVirgem, idCliente);
					
	        	}
	    	}
		}
		
		return true;
	}
}
