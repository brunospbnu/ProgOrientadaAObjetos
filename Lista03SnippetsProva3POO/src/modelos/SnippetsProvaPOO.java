package modelos;

// Descomente a linha abaixo se colocar este arquivo dentro de um pacote específico no Eclipse:
// package principal;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
// import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.io.StreamCorruptedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/*
 * ============================================================================
 *  SNIPPETS PRONTOS PARA CONSULTA OFFLINE - PROVA DE POO (JAVA)
 * ============================================================================
 *  Índice rápido (use Ctrl+F no Eclipse para pular direto ao bloco):
 *    [BLOCO 1] INTERFACES, IMPLEMENTS E POLIMORFISMO
 *    [BLOCO 2] SISTEMA DE ARQUIVOS (File, JFileChooser, listFiles, mkdirs, Files.move)
 *    [BLOCO 3] ARQUIVOS DE TEXTO (PrintWriter UTF-8, Append, Scanner linha a linha)
 *    [BLOCO 4] ARQUIVOS BINÁRIOS DE PRIMITIVOS (DataOutputStream / DataInputStream)
 *    [BLOCO 5] ACESSO DIRETO EM ARQUIVO BINÁRIO (RandomAccessFile - in-place)
 *    [BLOCO 6] SERIALIZAÇÃO DE OBJETOS (Serializable, ObjectInput/OutputStream)
 *    [BLOCO 7] MENU JOPTIONPANE BLINDADO + STRINGBUILDER
 *
 *  TABELA RÁPIDA DE BYTES (útil para RandomAccessFile / skipBytes / seek):
 *    boolean = 1 byte  | byte  = 1 byte
 *    short   = 2 bytes | char  = 2 bytes
 *    int     = 4 bytes | float = 4 bytes
 *    long    = 8 bytes | double = 8 bytes
 *    writeUTF(String) = 2 bytes de tamanho + bytes UTF-8 dos caracteres
 * ============================================================================
 */
public class SnippetsProvaPOO {

    public static void main(String[] args) {
        // Exemplo rápido de execução do BLOCO 1 (Interfaces):
        exemploUsoPolimorfismoInterface();
    }

    // ========================================================================
    // [BLOCO 1] INTERFACES, IMPLEMENTS E POLIMORFISMO
    // ========================================================================
    /*
     * REGRAS DE PROVA SOBRE INTERFACES:
     * 1. Interface define um CONTRATO (o que fazer), não o estado da instância.
     * 2. Métodos sem corpo são implicitamente "public abstract".
     * 3. Atributos declarados em interface são implicitamente "public static final" (constantes).
     * 4. Uma classe usa "implements" e pode implementar VÁRIAS interfaces (herança múltipla de tipos).
     * 5. Uma interface pode estender outra interface usando "extends".
     * 6. NÃO é possível instanciar interface diretamente: new Repositorio() -> ERRO DE COMPILAÇÃO.
     * 7. Ao implementar um método da interface na classe, ele PRECISA ser "public".
     */

    public interface Exportavel {
        String FORMATO_PADRAO = "UTF-8"; // implicitamente public static final
        String gerarResumo();            // implicitamente public abstract
    }

    public interface Auditavel {
        String getIdentificador();
    }

    // Classe concreta implementando múltiplas interfaces
    public static class RelatorioSimples implements Exportavel, Auditavel {
        private String titulo;
        private double valor;

        public RelatorioSimples(String titulo, double valor) {
            this.titulo = titulo;
            this.valor = valor;
        }

        @Override
        public String gerarResumo() {
            return titulo + " -> R$ " + String.format("%.2f", valor);
        }

        @Override
        public String getIdentificador() {
            return "REL-" + titulo.toUpperCase();
        }
    }

    public static void exemploUsoPolimorfismoInterface() {
        // Coleção tipada pela INTERFACE (aceita qualquer classe que dê "implements Exportavel")
        List<Exportavel> itens = new ArrayList<>();
        itens.add(new RelatorioSimples("Vendas", 1500.50));
        itens.add(new RelatorioSimples("Estoque", 320.00));

        StringBuilder sb = new StringBuilder("Resumos gerados via Interface:\n");
        for (Exportavel item : itens) {
            sb.append("\n- ").append(item.gerarResumo());
        }
        System.out.println(sb.toString());
    }

    // ========================================================================
    // [BLOCO 2] SISTEMA DE ARQUIVOS (File, JFileChooser, listFiles, mkdirs, move)
    // ========================================================================

    // 2.1 Selecionar PASTA com JFileChooser (troque DIRECTORIES_ONLY por FILES_ONLY para arquivo)
    public static File selecionarPasta() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecione a pasta desejada:");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        seletor.setAcceptAllFileFilterUsed(false);

        if (seletor.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            return null; // Usuário cancelou
        }

        File pasta = seletor.getSelectedFile();
        if (pasta == null || !pasta.exists() || !pasta.isDirectory()) {
            JOptionPane.showMessageDialog(null, "Selecione uma pasta válida.", "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return pasta;
    }

    // 2.2 Listar diretório de forma segura (trata null, vazio, soma em long e maior arquivo)
    public static String listarDiretorioSeguro(File pastaBase) {
        if (pastaBase == null || !pastaBase.exists() || !pastaBase.isDirectory()) {
            return "Caminho inválido ou pasta inexistente.";
        }

        File[] itens = pastaBase.listFiles();
        if (itens == null) {
            return "Falha na listagem (verifique permissões ou acesso ao diretório).";
        }
        if (itens.length == 0) {
            return "O diretório selecionado está vazio.";
        }

        StringBuilder info = new StringBuilder("Conteúdo de " + pastaBase.getName() + ":\n");
        int qntArquivos = 0;
        int qntPastas = 0;
        long somaBytes = 0; // Sempre usar long para File.length()
        File maiorArquivo = null;

        for (File atual : itens) {
            if (atual.isFile()) {
                long tamanho = atual.length();
                qntArquivos++;
                somaBytes += tamanho;

                if (maiorArquivo == null || tamanho > maiorArquivo.length()) {
                    maiorArquivo = atual;
                }
                info.append("\n[ARQUIVO] ").append(atual.getName())
                    .append(" (").append(tamanho).append(" bytes)");
            } else if (atual.isDirectory()) {
                qntPastas++;
                info.append("\n[PASTA]   ").append(atual.getName());
            }
        }

        info.append("\n\nArquivos: ").append(qntArquivos);
        info.append("\nSubpastas: ").append(qntPastas);
        info.append("\nTotal em bytes: ").append(somaBytes);
        info.append("\nMaior arquivo: ").append(maiorArquivo != null ? maiorArquivo.getName() : "Nenhum");

        return info.toString();
    }

    // 2.3 Criar subpasta verificando conflito (ex: já existe um ARQUIVO com o mesmo nome)
    public static boolean criarSubpastaSegura(File pastaBase, String nomeSubpasta) {
        File subpasta = new File(pastaBase, nomeSubpasta);
        if (subpasta.exists()) {
            if (subpasta.isDirectory()) {
                return true; // Já existe como pasta
            } else {
                // Conflito: existe um ARQUIVO comum com esse mesmo nome
                return false;
            }
        }
        return subpasta.mkdirs(); // mkdirs() cria pastas intermediárias se necessário
    }

    // 2.4 Mover arquivo sem sobrescrever (gera _2, _3 se já existir no destino)
    public static Path moverArquivoSemSobrescrever(File arquivoOrigem, File pastaDestino) throws IOException {
        String nome = arquivoOrigem.getName();
        int ultimoPonto = nome.lastIndexOf('.');

        String nomeBase = (ultimoPonto <= 0) ? nome : nome.substring(0, ultimoPonto);
        String extensao = (ultimoPonto < 0 || ultimoPonto == nome.length() - 1)
                ? ""
                : nome.substring(ultimoPonto + 1).toLowerCase();

        String sufixoExt = extensao.isEmpty() ? "" : "." + extensao;
        Path destino = pastaDestino.toPath().resolve(nomeBase + sufixoExt);

        int contador = 2;
        while (Files.exists(destino)) {
            destino = pastaDestino.toPath().resolve(nomeBase + "_" + contador + sufixoExt);
            contador++;
        }

        // ATENÇÃO: destino sempre deve ser PASTA + NOME DO ARQUIVO (usando .resolve)
        Files.move(arquivoOrigem.toPath(), destino);
        return destino;
    }

    // ========================================================================
    // [BLOCO 3] ARQUIVOS DE TEXTO (PrintWriter UTF-8 e Scanner)
    // ========================================================================

    // 3.1 Gravar arquivo texto SOBRESCREVENDO (UTF-8 + try-with-resources)
    public static void gravarTextoSobrescrevendo(File arquivo, List<String> linhas) throws IOException {
        try (PrintWriter pw = new PrintWriter(arquivo, StandardCharsets.UTF_8)) {
            for (String linha : linhas) {
                pw.println(linha); // println usa o separador de linha correto do SO
            }
        }
    }

    // 3.2 Gravar arquivo texto ACRESCENTANDO AO FINAL (append = true + UTF-8)
    public static void gravarTextoAppend(File arquivo, String novaLinha) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(arquivo, true);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             PrintWriter pw = new PrintWriter(osw)) {
            pw.println(novaLinha);
        }
    }

    // 3.3 Ler arquivo texto linha a linha no formato "nome;nota", validando linhas inválidas
    public static List<String> lerTextoComValidacao(File arquivoTexto) throws IOException {
        List<String> registrosValidos = new ArrayList<>();
        int numeroLinha = 0;

        try (Scanner sc = new Scanner(arquivoTexto, StandardCharsets.UTF_8)) {
            // SEMPRE usar hasNextLine() + nextLine() (next() quebra em espaços!)
            while (sc.hasNextLine()) {
                String linha = sc.nextLine();
                numeroLinha++;

                try {
                    String[] partes = linha.split(";", -1); // -1 preserva campos vazios nas pontas
                    if (partes.length != 2) {
                        throw new IllegalArgumentException("Quantidade de colunas inválida");
                    }

                    String nome = partes[0].trim();
                    if (nome.isEmpty()) {
                        throw new IllegalArgumentException("Nome vazio");
                    }

                    double nota = Double.parseDouble(partes[1].trim());
                    if (Double.isNaN(nota) || nota < 0.0 || nota > 10.0) {
                        throw new IllegalArgumentException("Nota fora do intervalo [0, 10]");
                    }

                    registrosValidos.add(nome + " -> " + nota);

                } catch (Exception e) {
                    System.out.println("Linha inválida ignorada (Linha " + numeroLinha + "): " + e.getMessage());
                }
            }
        }
        return registrosValidos;
    }

    // ========================================================================
    // [BLOCO 4] ARQUIVOS BINÁRIOS DE PRIMITIVOS (DataOutputStream / DataInputStream)
    // ========================================================================

    // 4.1 Gravar um registro primitivo no final do arquivo (append = true)
    // Ordem gravada: int (4B) -> double (8B) -> boolean (1B)
    public static void gravarRegistroBinario(File arquivo, int codigo, double valor, boolean ativo) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(arquivo, true);
             DataOutputStream dos = new DataOutputStream(fos)) {
            dos.writeInt(codigo);
            dos.writeDouble(valor);
            dos.writeBoolean(ativo);
        }
    }

    // 4.2 Ler todos os registros primitivos NA MESMA ORDEM em que foram gravados
    public static String lerRegistrosBinarios(File arquivo) throws IOException {
        if (!arquivo.exists()) {
            return "Arquivo binário ainda não existe.";
        }

        StringBuilder sb = new StringBuilder("Registros binários:\n");
        try (FileInputStream fis = new FileInputStream(arquivo);
             DataInputStream dis = new DataInputStream(fis)) {

            while (true) {
                try {
                    int codigo = dis.readInt();
                    double valor = dis.readDouble();
                    boolean ativo = dis.readBoolean();

                    sb.append("\nCódigo: ").append(codigo)
                      .append(" | Valor: ").append(valor)
                      .append(" | Ativo: ").append(ativo ? "Sim" : "Não");
                } catch (EOFException e) {
                    // EOFException indica o fim normal do arquivo em DataInputStream
                    break;
                }
            }
        }
        return sb.toString();
    }

    // ========================================================================
    // [BLOCO 5] ACESSO DIRETO EM ARQUIVO BINÁRIO (RandomAccessFile)
    // ========================================================================
    /*
     * Registro de tamanho fixo:
     *   codigo (int)      = 4 bytes
     *   quantidade (int)  = 4 bytes
     *   preco (double)    = 8 bytes
     *   TOTAL POR REGISTRO = 16 bytes
     */

    // 5.1 Localizar pelo código e atualizar SOMENTE os 4 bytes da quantidade no próprio arquivo
    public static boolean atualizarQuantidadeInPlace(File arquivo, int codigoProcurado, int novaQuantidade) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(arquivo, "rw")) {
            while (raf.getFilePointer() < raf.length()) {
                int codigoLido = raf.readInt(); // Avança 4 bytes -> ponteiro para exatamente na quantidade

                if (codigoLido == codigoProcurado) {
                    raf.writeInt(novaQuantidade); // Sobrescreve somente os 4 bytes da quantidade
                    return true;
                }

                // Não era o código: pula os 4 bytes da quantidade + 8 bytes do preço = 12 bytes
                raf.skipBytes(12);
            }
        }
        return false; // Código não encontrado
    }

    // 5.2 Exemplo de salto direto por índice (registro 0, 1, 2...) usando seek()
    public static double lerPrecoPorIndice(File arquivo, int indiceRegistro) throws IOException {
        final int TAMANHO_REGISTRO = 16; // 4 (int) + 4 (int) + 8 (double)
        final int OFFSET_PRECO = 8;      // pula codigo (4) + quantidade (4)

        try (RandomAccessFile raf = new RandomAccessFile(arquivo, "r")) {
            long posicao = (long) indiceRegistro * TAMANHO_REGISTRO + OFFSET_PRECO;
            if (posicao + 8 > raf.length()) {
                throw new IllegalArgumentException("Índice fora dos limites do arquivo.");
            }
            raf.seek(posicao);
            return raf.readDouble();
        }
    }

    // ========================================================================
    // [BLOCO 6] SERIALIZAÇÃO DE OBJETOS (Serializable, ObjectOutput/InputStream)
    // ========================================================================
    /*
     * PEGADINHAS CLÁSSICAS DE PROVA:
     * - Esquecer "implements Serializable" (na classe OU em um atributo objeto dela) -> NotSerializableException.
     * - Usar FileOutputStream(arquivo, true) com ObjectOutputStream -> StreamCorruptedException na leitura
     *   (pois cada ObjectOutputStream grava um cabeçalho de 4 bytes no arquivo!).
     *   SOLUÇÃO: sempre salvar a coleção inteira (List<T>) sobrescrevendo o arquivo.
     * - Alterar a classe sem manter o mesmo serialVersionUID -> InvalidClassException.
     * - Campos "static" e "transient" NÃO são serializados (voltam com valor padrão: null / 0 / false).
     */

    public static class ItemSerializavel implements Serializable {
        private static final long serialVersionUID = 1L;

        private int id;
        private String nome;
        private transient String senhaTemporaria; // NÃO será gravada no arquivo!
        private static int contadorGlobal = 0;    // static também NÃO é serializado!

        public ItemSerializavel(int id, String nome, String senhaTemporaria) {
            this.id = id;
            this.nome = nome;
            this.senhaTemporaria = senhaTemporaria;
            contadorGlobal++;
        }

        public int getId() { return id; }
        public String getNome() { return nome; }
        public String getSenhaTemporaria() { return senhaTemporaria; }
        public static int getContadorGlobal() { return contadorGlobal; }
    }

    // 6.1 Salvar lista inteira de objetos (sobrescreve o arquivo para evitar StreamCorruptedException)
    public static void salvarObjetos(File arquivo, List<ItemSerializavel> lista) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(arquivo);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(lista);
        } catch (NotSerializableException e) {
            throw new IOException("Alguma classe/atributo não implementa Serializable: " + e.getMessage(), e);
        }
    }

    // 6.2 Carregar lista inteira de objetos tratando as exceções clássicas
    @SuppressWarnings("unchecked")
    public static List<ItemSerializavel> carregarObjetos(File arquivo) throws IOException, ClassNotFoundException {
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }

        try (FileInputStream fis = new FileInputStream(arquivo);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (List<ItemSerializavel>) ois.readObject();
        } catch (InvalidClassException e) {
            throw new IOException("Versão incompatível da classe (serialVersionUID diferente).", e);
        } catch (StreamCorruptedException e) {
            throw new IOException("Arquivo corrompido ou gravado com append indevido.", e);
        }
    }

    // ========================================================================
    // [BLOCO 7] MENU JOPTIONPANE BLINDADO + STRINGBUILDER
    // ========================================================================

    public static void exemploMenuBlindado() {
        String textoMenu = "Menu:\n1 - Opção A\n2 - Opção B\n0 - Sair";
        int opcao = -1;

        do {
            String entrada = JOptionPane.showInputDialog(textoMenu);
            if (entrada == null) {
                break; // Evita loop infinito se o usuário clicar em Cancelar ou no X
            }

            try {
                opcao = Integer.parseInt(entrada.trim());
            } catch (NumberFormatException e) {
                opcao = -1; // Força cair no default
            }

            switch (opcao) {
                case 0:
                    JOptionPane.showMessageDialog(null, "Encerrando...");
                    break;
                case 1:
                    Integer numero = lerInteiroSeguro("Digite um número inteiro:");
                    if (numero == null) {
                        break; // Cancelou ou digitou inválido
                    }
                    JOptionPane.showMessageDialog(null, "Você digitou: " + numero);
                    break;
                case 2:
                    JOptionPane.showMessageDialog(null, "Executando Opção B...");
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Opção inválida!");
                    break;
            }
        } while (opcao != 0);
    }

    // Helper para ler inteiro no JOptionPane sem quebrar em cancelamento ou texto
    public static Integer lerInteiroSeguro(String mensagem) {
        String texto = JOptionPane.showInputDialog(mensagem);
        if (texto == null) {
            return null;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Valor informado não é um inteiro válido.", "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
