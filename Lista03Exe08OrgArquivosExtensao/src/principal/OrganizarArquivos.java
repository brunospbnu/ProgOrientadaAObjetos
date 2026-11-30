package principal;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/*
 * 08 - Organização de arquivos por extensão:
 *
 * Solicite o caminho de uma pasta e organize os arquivos localizados diretamente nela.
 * Crie subpastas conforme as extensões encontradas, como pdf, png e txt.
 * Agrupe extensões maiúsculas e minúsculas na mesma pasta e mova os arquivos sem extensão para
 * sem_extensao.
 * Se já houver um arquivo com o mesmo nome no destino, acrescente um sufixo numérico,
 * como em relatorio_2.pdf.
 * Restrinja a organização aos arquivos da pasta informada e preserve os arquivos que já estavam em suas subpastas.
 * Ao final, liste os arquivos movidos, seus destinos e as operações que falharam.
 */

public class OrganizarArquivos {

	public static void main(String[] args) {

		// 1. Configura o JFileChooser para permitir a escolha apenas de diretórios (pastas)
		JFileChooser seletor = new JFileChooser();
		seletor.setDialogTitle("Selecione a pasta para organizar os arquivos por extensão");
		seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		seletor.setAcceptAllFileFilterUsed(false);

		// Se o usuário cancelar ou fechar a janela, encerra o programa sem fazer alterações
		if (seletor.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return;
		}

		File pastaBase = seletor.getSelectedFile();

		// Garante que o caminho escolhido existe e é realmente uma pasta
		if (pastaBase == null || !pastaBase.exists() || !pastaBase.isDirectory()) {
			JOptionPane.showMessageDialog(
					null,
					"Selecione uma pasta válida.",
					"Erro",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		// 2. Lista apenas os itens que estão diretamente dentro da pasta selecionada
		// (não entra nas subpastas, preservando tudo o que já estava organizado nelas)
		File[] itens = pastaBase.listFiles();

		// listFiles() retorna null quando há falha de permissão ou erro de E/S no diretório
		if (itens == null) {
			JOptionPane.showMessageDialog(
					null,
					"Falha ao listar o conteúdo da pasta selecionada.",
					"Erro na Listagem",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		// Verifica se há ao menos um arquivo comum para organizar
		// (subpastas já existentes são ignoradas na movimentação)
		boolean possuiArquivoParaOrganizar = false;
		for (File item : itens) {
			if (item.isFile()) {
				possuiArquivoParaOrganizar = true;
				break;
			}
		}

		if (itens.length == 0 || !possuiArquivoParaOrganizar) {
			JOptionPane.showMessageDialog(
					null,
					"Não há arquivos diretamente na pasta para organizar. Nenhuma ação foi executada."
			);
			return;
		}

		// Exibe uma prévia do conteúdo da pasta e pede confirmação antes de mover
		StringBuilder previa = new StringBuilder("Itens encontrados diretamente na pasta:\n");
		for (File item : itens) {
			previa.append("\n- ").append(item.getName())
				  .append(item.isDirectory() ? " [Pasta - será preservada]" : " [Arquivo]");
		}
		previa.append("\n\nDeseja continuar com a organização?");

		int confirmacao = JOptionPane.showConfirmDialog(
				null,
				previa.toString(),
				"Confirmar Organização",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.QUESTION_MESSAGE
		);

		if (confirmacao != JOptionPane.YES_OPTION) {
			JOptionPane.showMessageDialog(null, "Operação cancelada pelo usuário.");
			return;
		}

		// 3. Acumula separadamente os sucessos e as falhas para o relatório final
		StringBuilder movidosLog = new StringBuilder();
		StringBuilder falhasLog = new StringBuilder();
		int totalMovidos = 0;
		int totalFalhas = 0;

		
		
		
		for (File arquivo : itens) {
			// Restringe a organização estritamente aos arquivos do primeiro nível;
			// subpastas e seus conteúdos internos são preservados intactos
			if (!arquivo.isFile()) {
				continue; 
				//o comando continue serve para pular o restante da repetição atual do laço (for) e ir direto para o próximo item.
				//encerra apenas a volta atual e vai para a próxima iteração do for.
			}

			String nomeOriginal = arquivo.getName();

			// Descobre o nome base e a extensão normalizada em minúsculas
			String nomeBase = obterNomeBase(nomeOriginal);
			String extensao = obterExtensaoNormalizada(nomeOriginal);

			// Se não houver extensão (ex.: "LEIAME" ou nome terminado em ponto), usa "sem_extensao";
			// caso contrário, usa a extensão em minúsculas (ex.: "PDF" e "pdf" vão para "pdf")
			String nomeSubpasta = extensao.isEmpty() ? "sem_extensao" : extensao;
			File subpastaDestino = new File(pastaBase, nomeSubpasta);

			// Cria a subpasta caso ainda não exista (mkdirs() não falha se já existir)
			if (!subpastaDestino.exists() && !subpastaDestino.mkdirs()) {
				totalFalhas++;
				falhasLog.append("\n- Arquivo '").append(nomeOriginal)
						 .append("': não foi possível criar a subpasta '").append(nomeSubpasta).append("'.");
				continue;
			}

			// Garante que o arquivo de destino não sobrescreva outro arquivo já existente,
			// adicionando sufixo numérico (_2, _3, ...) quando necessário
			Path destinoFinal = resolverDestinoSemSobrescrita(subpastaDestino.toPath(), nomeBase, extensao);

			try {
				// Passamos o caminho COMPLETO do arquivo de destino (pasta + nome do arquivo),
				// nunca apenas o caminho da pasta — evitando que o destino seja tratado como alvo direto
				Files.move(arquivo.toPath(), destinoFinal);

				totalMovidos++;
				movidosLog.append("\n- '").append(nomeOriginal)
						  .append("' -> '").append(destinoFinal.toString()).append("'");

			} catch (IOException e) {
				// Captura falhas reais (ex.: arquivo aberto em outro programa, sem permissão, etc.)
				// e registra no relatório sem interromper os demais arquivos
				totalFalhas++;
				falhasLog.append("\n- '").append(nomeOriginal)
						 .append("' -> Falha ao mover: ").append(e.getMessage());
			}
		}

		// 4. Monta e exibe o relatório consolidado ao final
		StringBuilder relatorioFinal = new StringBuilder("Resumo da Organização:\n");

		relatorioFinal.append("\nArquivos movidos (").append(totalMovidos).append("):");
		if (totalMovidos == 0) {
			relatorioFinal.append("\nNenhum arquivo foi movido.");
		} else {
			relatorioFinal.append(movidosLog);
		}

		relatorioFinal.append("\n\nOperações com falha (").append(totalFalhas).append("):");
		if (totalFalhas == 0) {
			relatorioFinal.append("\nNenhuma falha registrada.");
		} else {
			relatorioFinal.append(falhasLog);
		}

		JOptionPane.showMessageDialog(
				null,
				relatorioFinal.toString(),
				"Resultado da Organização",
				JOptionPane.INFORMATION_MESSAGE
		);
	}

	/*
	 * Retorna a extensão do arquivo em letras minúsculas (sem o ponto),
	 * ou uma String vazia caso o arquivo não tenha extensão válida.
	 *
	 * Exemplos:
	 * - "relatorio.PDF" -> "pdf"
	 * - "foto.minha.Png" -> "png"
	 * - "arquivo_sem_extensao" -> ""
	 * - "arquivo." -> ""
	 */
	private static String obterExtensaoNormalizada(String nomeArquivo) {
		/*
		 * O método .lastIndexOf('.') da classe String procura a última ocorrência do caractere ponto ('.') dentro de um texto, 
		 * varrendo a string de trás para frente, e retorna o índice (posição) onde ele foi encontrado (lembrando que em Java a contagem de posições começa no 0).
		 * Se o texto não tiver nenhum ponto, o método retorna -1.
		 */
		
		int ultimoPonto = nomeArquivo.lastIndexOf('.');
		

		// Se não há ponto, ou se ele está no último caractere, não há extensão após o ponto
		
		if (ultimoPonto < 0 || ultimoPonto == nomeArquivo.length() - 1) {
			
			// ultimoPonto < 0: significa que retornou -1 (não existe ponto no nome do arquivo).
			// ultimoPonto == nomeArquivo.length() - 1: 
			// significa que o ponto é o último caractere do nome (ex.: "arquivo."), 
			// então não existe texto nenhum depois dele para formar uma extensão.
			
			return "";
		}

		return nomeArquivo.substring(ultimoPonto + 1).toLowerCase();
		// recorta a partir de 1 posição depois do ponto até o final da string, pegando apenas a extensão sem o ponto
	}

	/*
	 * Retorna a parte do nome do arquivo antes da última extensão.
	 * Se não houver extensão, retorna o próprio nome do arquivo.
	 *
	 * Exemplos:
	 * - "relatorio.pdf" -> "relatorio"
	 * - "arquivo.v1.txt" -> "arquivo.v1"
	 * - "README" -> "README"
	 */
	private static String obterNomeBase(String nomeArquivo) {
		int ultimoPonto = nomeArquivo.lastIndexOf('.');
		if (ultimoPonto <= 0) {
			return nomeArquivo;
		}
		return nomeArquivo.substring(0, ultimoPonto);
		// recorta do início (0) até antes do último ponto, pegando apenas o nome base (ex.: "backup.2026.11").
	}

	/*
	 * Monta o caminho final dentro da subpasta de destino.
	 * Caso já exista um arquivo com o mesmo nome, testa sufixos numéricos
	 * a partir de 2 (ex.: relatorio_2.pdf, relatorio_3.pdf...) até encontrar um livre.
	 */
	private static Path resolverDestinoSemSobrescrita(Path pastaDestino, String nomeBase, String extensao) {
		String sufixoExtensao = extensao.isEmpty() ? "" : "." + extensao;
		Path candidato = pastaDestino.resolve(nomeBase + sufixoExtensao);

		// Se o nome original ainda não existe na pasta de destino, usa ele mesmo
		if (!Files.exists(candidato)) {
			return candidato;
		}

		// Começa em 2 conforme o exemplo do enunciado ("relatorio_2.pdf")
		int contador = 2;
		while (true) {
			String nomeComIndice = nomeBase + "_" + contador + sufixoExtensao;
			candidato = pastaDestino.resolve(nomeComIndice);
			if (!Files.exists(candidato)) {
				return candidato;
			}
			contador++;
		}
	}
}