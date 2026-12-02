package principal;

import java.io.FileNotFoundException;

import javax.swing.JOptionPane;

public class Sistema {
	
	private Agenda agenda;
	
	public static void main(String[] args) {
		new Sistema();
	}
	
	public Sistema() {
		/* 
		 Teste inicial da professora:
		 
		try {
			
			Agenda agenda = new Agenda();
			Contato c1 = new Contato(3, "Luciana", "2222");
			Contato c2 = new Contato(4, "Maria", "33333");
			agenda.cadastrar(c1);
			agenda.cadastrar(c2);
			
			System.out.println("\nAntes da alteração: \n" +agenda.listar());
			
			agenda.alterarContato(4, new Contato(4, "Augusto", "1111"));
			
			System.out.println("\nApós alteração: \n" + agenda.listar());
			
			
		} catch (FileNotFoundException | IllegalArgumentException e) {
			
			System.out.println(e.getMessage());
			
		}
		
		*/
		
		// Sistema completo:
		
		try {
			this.agenda = new Agenda();
			executarMenu();
		} catch (FileNotFoundException e) {
			JOptionPane.showMessageDialog(null, "Erro ao inicializar a agenda: " + e.getMessage(),
					"Erro", JOptionPane.ERROR_MESSAGE);
		}
		
	}
	
	private void executarMenu() {
		String menu = "=== AGENDA DE CONTATOS ===\n"
				+ "1 - Cadastrar contato\n"
				+ "2 - Listar contatos\n"
				+ "3 - Buscar contato por código\n"
				+ "4 - Alterar contato\n"
				+ "5 - Excluir contato\n"
				+ "0 - Sair\n\n"
				+ "Escolha uma opção:";

		int opcao = -1;

		do {
			String entrada = JOptionPane.showInputDialog(null, menu, "Sistema de Agenda", JOptionPane.QUESTION_MESSAGE);
			if (entrada == null) {
				break;
			}

			try {
				opcao = Integer.parseInt(entrada.trim());

				switch (opcao) {
				case 1:
					cadastrar();
					break;
				case 2:
					listar();
					break;
				case 3:
					buscar();
					break;
				case 4:
					alterar();
					break;
				case 5:
					excluir();
					break;
				case 0:
					JOptionPane.showMessageDialog(null, "Encerrando o sistema.");
					break;
				default:
					JOptionPane.showMessageDialog(null, "Opção inválida!", "Aviso", JOptionPane.WARNING_MESSAGE);
				}
			} catch (NumberFormatException e) {
				JOptionPane.showMessageDialog(null, "Digite um número inteiro válido.", "Erro", JOptionPane.ERROR_MESSAGE);
			} catch (IllegalArgumentException | FileNotFoundException e) {
				JOptionPane.showMessageDialog(null, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
			}

		} while (opcao != 0);
	}

	private void cadastrar() throws FileNotFoundException {
		String codStr = JOptionPane.showInputDialog("Digite o código do contato:");
		if (codStr == null) return;
		int codigo = Integer.parseInt(codStr.trim());

		String nome = JOptionPane.showInputDialog("Digite o nome do contato:");
		if (nome == null) return;

		String telefone = JOptionPane.showInputDialog("Digite o telefone do contato:");
		if (telefone == null) return;

		agenda.cadastrar(new Contato(codigo, nome.trim(), telefone.trim()));
		JOptionPane.showMessageDialog(null, "Contato cadastrado com sucesso!");
	}

	private void listar() {
		String lista = agenda.listar();
		if (lista.isEmpty()) {
			JOptionPane.showMessageDialog(null, "Nenhum contato cadastrado.");
		} else {
			JOptionPane.showMessageDialog(null, "Contatos cadastrados:" + lista, "Lista de Contatos",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void buscar() {
		String codStr = JOptionPane.showInputDialog("Digite o código do contato para busca:");
		if (codStr == null) return;
		int codigo = Integer.parseInt(codStr.trim());

		Contato c = agenda.buscar(codigo);
		if (c == null) {
			JOptionPane.showMessageDialog(null, "Contato não encontrado.", "Busca", JOptionPane.WARNING_MESSAGE);
		} else {
			String msg = "Código: " + c.getCodigo()
					+ "\nNome: " + c.getNome()
					+ "\nTelefone: " + c.getTelefone();
			JOptionPane.showMessageDialog(null, msg, "Contato Encontrado", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void alterar() throws FileNotFoundException {
		String codStr = JOptionPane.showInputDialog("Digite o código do contato que deseja alterar:");
		if (codStr == null) return;
		int codigo = Integer.parseInt(codStr.trim());

		Contato existente = agenda.buscar(codigo);
		if (existente == null) {
			JOptionPane.showMessageDialog(null, "Contato não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}

		String novoNome = JOptionPane.showInputDialog("Digite o novo nome:", existente.getNome());
		if (novoNome == null) return;

		String novoTelefone = JOptionPane.showInputDialog("Digite o novo telefone:", existente.getTelefone());
		if (novoTelefone == null) return;

		agenda.alterarContato(codigo, new Contato(codigo, novoNome.trim(), novoTelefone.trim()));
		JOptionPane.showMessageDialog(null, "Contato alterado com sucesso!");
	}

	private void excluir() throws FileNotFoundException {
		String codStr = JOptionPane.showInputDialog("Digite o código do contato que deseja excluir:");
		if (codStr == null) return;
		int codigo = Integer.parseInt(codStr.trim());

		Contato removido = agenda.excluirContato(codigo);
		if (removido == null) {
			JOptionPane.showMessageDialog(null, "Contato não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(null, "Contato \"" + removido.getNome() + "\" excluído com sucesso!");
		}
	}
	
	
}
