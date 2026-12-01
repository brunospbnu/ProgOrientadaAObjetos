package principal;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/*
 * 09 - Inventário recursivo com exportação em texto:
 *
 * Solicite o caminho de uma pasta-raiz e percorra toda a sua estrutura, incluindo as
 * subpastas em qualquer nível de profundidade.
 * Gere um arquivo inventario.csv, fora da pasta analisada, com o caminho relativo à raiz,
 * a extensão e o tamanho em bytes de cada arquivo encontrado.
 * Exiba a quantidade de arquivos, a quantidade de subpastas, o tamanho total dos arquivos
 * e o caminho do maior arquivo, quando houver. Exclua a pasta-raiz da contagem.
 * Se uma subpasta não puder ser listada, informe seu caminho e continue a análise das demais.
 */
public class InventarioRecursivo {

	// Atributos de instância para acumular os resultados durante a recursão
	private int quantidadeArquivos;
	private int quantidadeSubpastas;
	private long tamanhoTotalBytes; // Sempre usar long para somar tamanhos de arquivos (File.length() retorna long)
	private File maiorArquivo;
	private List<String> subpastasComErro;

	public static void main(String[] args) {
		new InventarioRecursivo().executar();
	}

	public InventarioRecursivo() {
		this.quantidadeArquivos = 0;
		this.quantidadeSubpastas = 0;
		this.tamanhoTotalBytes = 0L;
		this.maiorArquivo = null;
		this.subpastasComErro = new ArrayList<>();
	}

	public void executar() {
		// 1. Solicita a pasta-raiz ao usuário
		File pastaRaiz = selecionarPastaRaiz();
		if (pastaRaiz == null) {
			return; // Usuário cancelou ou escolheu algo inválido
		}

		// 2. Define o local do inventario.csv FORA da pasta analisada
		// Se a pasta-raiz tiver uma pasta pai (ex.: C:\Projetos\Teste -> pai é C:\Projetos),
		// salvamos na pasta pai. Se for a raiz do disco (ex.: C:\, onde getParentFile() é null),
		// salvamos na pasta atual de execução do programa.
		File pastaDestinoCsv = pastaRaiz.getParentFile();
		File arquivoCsv = (pastaDestinoCsv != null && pastaDestinoCsv.canWrite())
				? new File(pastaDestinoCsv, "inventario.csv")
				: new File("inventario.csv");

		// 3. Abre o PrintWriter em UTF-8 com try-with-resources (garante o fechamento automático)
		try (PrintWriter pw = new PrintWriter(arquivoCsv, StandardCharsets.UTF_8)) {
			// Escreve o cabeçalho do CSV (usando ';' como separador padrão para abrir bem no Excel em PT-BR)
			pw.println("caminho_relativo;extensao;tamanho_bytes");

			// Inicia a varredura recursiva a partir da pasta-raiz
			// Obs.: a própria pasta-raiz NÃO é somada em quantidadeSubpastas
			percorrerRecursivamente(pastaRaiz, pastaRaiz.toPath(), pw);

		} catch (IOException e) {
			JOptionPane.showMessageDialog(
					null,
					"Erro ao gerar o arquivo inventario.csv:\n" + e.getMessage(),
					"Erro de E/S",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		// 4. Monta e exibe o resumo final da análise
		exibirResumo(pastaRaiz, arquivoCsv);
	}

	/*
	 * Método recursivo que percorre um diretório e todas as suas subpastas em qualquer profundidade.
	 *
	 * @param diretorioAtual Pasta que está sendo inspecionada nesta chamada recursiva.
	 * @param caminhoRaiz    Path da pasta-raiz original (usado para calcular o caminho relativo).
	 * @param pw             PrintWriter aberto para gravar cada arquivo encontrado no CSV.
	 */
	private void percorrerRecursivamente(File diretorioAtual, Path caminhoRaiz, PrintWriter pw) {
		File[] itens = diretorioAtual.listFiles();

		// Se listFiles() retornar null, significa que a pasta não pôde ser listada
		// (ex.: falta de permissão do sistema operacional). Registra o erro e continua!
		if (itens == null) {
			subpastasComErro.add(diretorioAtual.getAbsolutePath());
			return;
		}

		for (File item : itens) {
			if (item.isDirectory()) {
				// É uma subpasta: contabiliza e chama o próprio método para entrar nela (recursão)
				quantidadeSubpastas++;
				percorrerRecursivamente(item, caminhoRaiz, pw);

			} else if (item.isFile()) {
				// É um arquivo: contabiliza quantidade e soma o tamanho em bytes
				long tamanho = item.length();
				quantidadeArquivos++;
				tamanhoTotalBytes += tamanho;

				// Atualiza a referência do maior arquivo encontrado até o momento
				if (maiorArquivo == null || tamanho > maiorArquivo.length()) {
					maiorArquivo = item;
				}

				// Calcula o caminho relativo à pasta-raiz
				// Exemplo: raiz = C:\Docs, arquivo = C:\Docs\2026\nota.pdf -> relativo = 2026\nota.pdf
				String caminhoRelativo = caminhoRaiz.relativize(item.toPath()).toString();
				String extensao = obterExtensao(item.getName());

				// Grava a linha no inventario.csv
				pw.println(caminhoRelativo + ";" + extensao + ";" + tamanho);
			}
		}
	}

	/*
	 * Extrai a extensão do arquivo em letras minúsculas (sem o ponto).
	 * Caso o arquivo não tenha extensão, retorna "sem_extensao".
	 */
	private String obterExtensao(String nomeArquivo) {
		int ultimoPonto = nomeArquivo.lastIndexOf('.');
		if (ultimoPonto <= 0 || ultimoPonto == nomeArquivo.length() - 1) {
			return "sem_extensao";
		}
		return nomeArquivo.substring(ultimoPonto + 1).toLowerCase();
	}

	private File selecionarPastaRaiz() {
		JFileChooser seletor = new JFileChooser();
		seletor.setDialogTitle("Selecione a pasta-raiz para o inventário recursivo");
		seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		seletor.setAcceptAllFileFilterUsed(false);

		if (seletor.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return null;
		}

		File pasta = seletor.getSelectedFile();
		if (pasta == null || !pasta.exists() || !pasta.isDirectory()) {
			JOptionPane.showMessageDialog(null, "Selecione uma pasta válida.", "Erro", JOptionPane.ERROR_MESSAGE);
			return null;
		}
		return pasta;
	}

	private void exibirResumo(File pastaRaiz, File arquivoCsv) {
		StringBuilder resumo = new StringBuilder();
		resumo.append("Inventário concluído!\n\n");
		resumo.append("Pasta-raiz analisada: ").append(pastaRaiz.getAbsolutePath()).append("\n");
		resumo.append("Arquivo CSV gerado em: ").append(arquivoCsv.getAbsolutePath()).append("\n\n");

		resumo.append("Quantidade de arquivos: ").append(quantidadeArquivos).append("\n");
		resumo.append("Quantidade de subpastas: ").append(quantidadeSubpastas).append("\n");
		resumo.append("Tamanho total dos arquivos: ").append(tamanhoTotalBytes).append(" bytes\n");

		if (maiorArquivo != null) {
			String caminhoRelativoMaior = pastaRaiz.toPath().relativize(maiorArquivo.toPath()).toString();
			resumo.append("Maior arquivo: ").append(caminhoRelativoMaior)
				  .append(" (").append(maiorArquivo.length()).append(" bytes)\n");
		} else {
			resumo.append("Maior arquivo: Nenhum arquivo encontrado.\n");
		}

		if (!subpastasComErro.isEmpty()) {
			resumo.append("\nSubpastas que não puderam ser listadas (").append(subpastasComErro.size()).append("):");
			for (String caminhoErro : subpastasComErro) {
				resumo.append("\n- ").append(caminhoErro);
			}
		}

		JOptionPane.showMessageDialog(null, resumo.toString(), "Resumo do Inventário", JOptionPane.INFORMATION_MESSAGE);
	}
}