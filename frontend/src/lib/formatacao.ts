export function apenasDigitos(valor?: string | null): string {
  return (valor ?? "").replace(/\D/g, "");
}

export function formatarTelefone(valor?: string | null): string {
  const digitos = apenasDigitos(valor).slice(0, 11);
  if (!digitos) return "";
  if (digitos.length <= 2) return `(${digitos}`;
  if (digitos.length <= 6) return `(${digitos.slice(0, 2)}) ${digitos.slice(2)}`;
  if (digitos.length <= 10) {
    return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 6)}-${digitos.slice(6)}`;
  }
  return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 7)}-${digitos.slice(7)}`;
}

export function formatarCep(valor?: string | null): string {
  const digitos = apenasDigitos(valor).slice(0, 8);
  if (digitos.length <= 5) return digitos;
  return `${digitos.slice(0, 5)}-${digitos.slice(5)}`;
}

export function formatarCpf(valor?: string | null): string {
  const digitos = apenasDigitos(valor).slice(0, 11);
  if (digitos.length <= 3) return digitos;
  if (digitos.length <= 6) return `${digitos.slice(0, 3)}.${digitos.slice(3)}`;
  if (digitos.length <= 9) {
    return `${digitos.slice(0, 3)}.${digitos.slice(3, 6)}.${digitos.slice(6)}`;
  }
  return `${digitos.slice(0, 3)}.${digitos.slice(3, 6)}.${digitos.slice(6, 9)}-${digitos.slice(9)}`;
}

// Renda é valor inteiro em reais (backend usa Long): digitar 800 mostra
// R$ 800,00 e envia 800, sem multiplicar nem dividir por 100.
export function formatarMoeda(valor?: number | null): string {
  if (valor == null) return "";
  return valor.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

// Tecla digitada no campo de renda: cada dígito entra como real inteiro.
// Retorna null quando a tecla não deve ser tratada aqui.
export function aplicarTeclaMoeda(
  valorAtual: number | undefined,
  tecla: string
): number | undefined | null {
  if (/^\d$/.test(tecla)) {
    return (valorAtual ?? 0) * 10 + Number(tecla);
  }
  if (tecla === "Backspace") {
    if (!valorAtual) return undefined;
    const novo = Math.floor(valorAtual / 10);
    return novo === 0 ? undefined : novo;
  }
  if (tecla === "Delete") return undefined;
  return null;
}

// Colar um valor pronto (ex.: "R$ 1.234,56") vira o número em reais.
export function parseMoeda(valor: string): number | undefined {
  const limpo = valor.replace(/[^\d.,]/g, "");
  if (!limpo) return undefined;
  const numero = Number(limpo.replace(/\./g, "").replace(",", "."));
  return Number.isNaN(numero) ? undefined : Math.round(numero);
}

// Data só com dia/mês/ano (yyyy-MM-dd) é formatada sem passar por Date,
// para o fuso não deslocar o dia exibido.
export function formatarData(valor?: string | null): string {
  if (!valor) return "";
  const [ano, mes, dia] = valor.slice(0, 10).split("-");
  if (!ano || !mes || !dia) return valor;
  return `${dia}/${mes}/${ano}`;
}

export function calcularIdade(dataNascimento?: string | null): number | null {
  if (!dataNascimento) return null;
  const [ano, mes, dia] = dataNascimento.slice(0, 10).split("-").map(Number);
  if (!ano || !mes || !dia) return null;
  const hoje = new Date();
  let idade = hoje.getFullYear() - ano;
  const aniversarioPassou =
    hoje.getMonth() + 1 > mes ||
    (hoje.getMonth() + 1 === mes && hoje.getDate() >= dia);
  if (!aniversarioPassou) idade -= 1;
  return idade;
}
