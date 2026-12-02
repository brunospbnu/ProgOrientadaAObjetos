package principal;

public class Equipamento {
	
	private int id;
	private String codigoEquipamento;
	private int quantidade;
	
	public Equipamento(int id, String codigo, int quantidade) throws IllegalArgumentException {
		setId(id);
		setCodigoEquipamento(codigo);
		setQuantidade(quantidade);
	}

	public int getId() {
		return id;
	}

	public void setId(int id) throws IllegalArgumentException {
		if (id <= 0) {
			throw new IllegalArgumentException("O identificador deve ser um numero inteiro positivo !!");
		}
		this.id = id;
	}

	public String getCodigoEquipamento() {
		return codigoEquipamento;
	}

	public void setCodigoEquipamento(String codigoEquipamento) throws IllegalArgumentException {
		if (codigoEquipamento.length() < 1 || codigoEquipamento.length() > 20 || codigoEquipamento.isBlank() || codigoEquipamento == null) {
			throw new IllegalArgumentException("O codigo não pode estar em branco e deve conter entre de 1 até 20 caracteres !!");
		}
		this.codigoEquipamento = codigoEquipamento;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public void setQuantidade(int quantidade) throws IllegalArgumentException {
		if (id <= 0) {
			throw new IllegalArgumentException("A quantidade deve ser um numero inteiro positivo !!");
		}
		this.quantidade = quantidade;
	}
	
	
}
