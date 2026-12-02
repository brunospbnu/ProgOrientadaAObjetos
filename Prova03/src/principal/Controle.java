package principal;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class Controle {
	
	private File pastaEntrada;
	private File[] arquivos;
	private Map<Integer, Equipamento> equipamentos;
	private int qntArquivosProcessados;
	private int qntAceitos;
	private int qntRejeitados;
	
	
	public Controle() {
		pastaEntrada = selecionarPasta();
		arquivos = selecionarArquivos();
		try {
			equipamentos = lerArquivoEquipamentos();
		} catch (FileNotFoundException e) {
			JOptionPane.showMessageDialog(null, "Arquivo não encontrado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		} catch (NullPointerException e) {
			JOptionPane.showMessageDialog(null, "Nenhum arquivo selecionado. O programa será finalizado.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		// Adicionado depois:
		gerarRelatorio();
		
	}
	
    public File selecionarPasta() {
    	JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecione a pasta:");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        seletor.setAcceptAllFileFilterUsed(false);

        if (seletor.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            return null; // Usuário cancelou
        }

        File pasta = seletor.getSelectedFile();
        if (pasta == null || !pasta.exists() || !pasta.isDirectory()) {
            JOptionPane.showMessageDialog(null, "Selecione uma pasta valida", "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return pasta;
    }
    
    public File[] selecionarArquivos() {
    	
    	File[] arquivos = pastaEntrada.listFiles();
    	
    	if (arquivos.length < 1) {
			throw new IllegalArgumentException("A pasta está vazia");
		}

    	ArrayList<File> arquivosValidos = new ArrayList<File>();
    	String txt = ".txt";
    	
    	for (File file : arquivos) {
    		
    		String nomearquivo = file.getName();
    		
			if (nomearquivo.endsWith(txt)) {
				arquivosValidos.add(file);
			}
		}
    	return arquivos;
    	
    }
    
    
    public Map<Integer, Equipamento> lerArquivoEquipamentos() throws FileNotFoundException {
		
		Map<Integer, Equipamento> equip = null;
		
		for (File file : arquivos) {
			
			try {
				equip = new HashMap<>();
				@SuppressWarnings("resource")
				Scanner leitor = new Scanner(file);
				while (leitor.hasNext()) {
					String linha = leitor.nextLine(); // id;codigoEquipamento;quantidade
					if (linha.isBlank()) {
						continue;
					}
					String[] partes = linha.split(";"); 
					if (partes.length != 3) {
						continue;
					}
					qntArquivosProcessados++;
					Equipamento e = new Equipamento(Integer.parseInt(partes[0].trim()), partes[1].trim(), Integer.parseInt(partes[2].trim()));
					
					if (equip.containsKey(e.getId())) {
						qntRejeitados++;
						continue;
					}
					
					equip.put(e.getId(), e);
					qntAceitos++;
				}
			} catch (FileNotFoundException e) {
				
			}
			
		}
		
		return equip;
	}
    
    
    public void gerarRelatorio() {
    	File subpasta = new File(pastaEntrada, "saida");
    	subpasta.mkdir();
    	
    	File relatorio = new File(subpasta, "relatorio.txt");
    	
    	try (FileOutputStream fis = new FileOutputStream(relatorio);
				DataOutputStream dos = new DataOutputStream(fis)) {
    		
    		dos.writeUTF("Quantidade de arquivos processados: " + qntArquivosProcessados);
    		dos.writeUTF("Quantidade de arquivos aceitos: " + qntAceitos);
    		dos.writeUTF("Quantidade de arquivos rejeitados: " + qntRejeitados);
    		
    		dos.close();
    		
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Erro ao gravar relatório");
			return;
		}
    	
    }
    
    public void gravarBinario() {
    	
    	File arquivoBinario = new File(pastaEntrada, "binario.dat");
    	
    	
    	// Não deu tempo.
    	
    	
    }
    

    public static void main(String[] args) {
		new Controle();
	}


}
