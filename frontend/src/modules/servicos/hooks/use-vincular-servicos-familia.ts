// modules/servicos/hooks/use-vincular-servicos-familia.ts

"use client";

import { useEffect, useMemo, useState } from "react";
import { servicoService } from "../services/servico-service";
import { vinculoServicoService } from "../services/vinculo-servico-service";
import type { Servico } from "../types/servico";
import type { VinculoPessoaServico } from "../types/vinculo-servico";
import type { FamiliaDTO, PessoaDTO } from "../../familias/types/familia";

type Etapa = "lista" | "confirmarDesligamento" | "confirmarSuspensao";

export function useVincularServicosFamilia(familia: FamiliaDTO | null, open: boolean) {
  const membros: PessoaDTO[] = useMemo(() => {
    if (!familia) return [];
    return [familia.pessoaReferencia, ...familia.membrosDaFamilia].filter(
      (p): p is PessoaDTO => !!p?.id
    );
  }, [familia]);

  // vínculos de todos os membros da família (todos, não só ativos, pra manter histórico se precisar depois)
  const [vinculosPorPessoa, setVinculosPorPessoa] = useState<Record<number, VinculoPessoaServico[]>>({});
  const [loadingVinculos, setLoadingVinculos] = useState(false);

  const [servicosAtivos, setServicosAtivos] = useState<Servico[]>([]);
  const [loadingServicos, setLoadingServicos] = useState(false);

  // --- form de novo vínculo ---
  const [servicoSelecionadoId, setServicoSelecionadoId] = useState<number | null>(null);
  const [pessoaIdsParaVincular, setPessoaIdsParaVincular] = useState<Set<number>>(new Set());

  // --- desligamento ---
  const [vinculoIdParaDesligar, setVinculoIdParaDesligar] = useState<number | null>(null);
  const [vinculoIdParaSuspender, setVinculoIdParaSuspender] = useState<number | null>(null);
  const [etapa, setEtapa] = useState<Etapa>("lista");
  const [motivoSaida, setMotivoSaida] = useState("");

  const [submitting, setSubmitting] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [sucesso, setSucesso] = useState<string | null>(null);
  // mensagem de ação que NÃO fecha o modal (reativar suspenso)
  const [mensagem, setMensagem] = useState<string | null>(null);

  const formKey = `${familia?.id ?? "none"}-${open}`;
  const [prevFormKey, setPrevFormKey] = useState(formKey);
  if (formKey !== prevFormKey) {
    setPrevFormKey(formKey);
    setServicoSelecionadoId(null);
    setPessoaIdsParaVincular(new Set());
    setVinculoIdParaDesligar(null);
    setVinculoIdParaSuspender(null);
    setEtapa("lista");
    setMotivoSaida("");
    setErro(null);
    setSucesso(null);
    setMensagem(null);
  }

  async function recarregarVinculos() {
    if (membros.length === 0) return;
    setLoadingVinculos(true);
    try {
      const resultados = await Promise.all(
        membros.map((m) => vinculoServicoService.listarPorPessoa(m.id!))
      );
      const mapa: Record<number, VinculoPessoaServico[]> = {};
      membros.forEach((m, i) => (mapa[m.id!] = resultados[i]));
      setVinculosPorPessoa(mapa);
    } catch {
      setErro("Erro ao carregar vínculos da família");
    } finally {
      setLoadingVinculos(false);
    }
  }

  useEffect(() => {
    if (!open || membros.length === 0) return;
    void recarregarVinculos();
  }, [open, familia?.id]);

  useEffect(() => {
    if (!open) return;
    setLoadingServicos(true);
    servicoService
      .listarAtivos()
      .then(setServicosAtivos)
      .catch(() => setErro("Erro ao carregar serviços"))
      .finally(() => setLoadingServicos(false));
  }, [open]);

  // vínculos suspensos dos membros — aparecem na tela com reativar/encerrar
  const vinculosSuspensos = useMemo(() => {
    const lista: VinculoPessoaServico[] = [];
    Object.values(vinculosPorPessoa).forEach((vinculos) => {
      vinculos.forEach((v) => {
        if (v.status === "SUSPENSO") lista.push(v);
      });
    });
    return lista;
  }, [vinculosPorPessoa]);

  // vínculos ativos dos membros — aparecem na tela com a ação de suspender
  const vinculosAtivos = useMemo(() => {
    const lista: VinculoPessoaServico[] = [];
    Object.values(vinculosPorPessoa).forEach((vinculos) => {
      vinculos.forEach((v) => {
        if (v.status === "ATIVO") lista.push(v);
      });
    });
    return lista;
  }, [vinculosPorPessoa]);

  // pessoas já vinculadas (ATIVO ou SUSPENSO) ao serviço selecionado — não devem
  // aparecer para seleção; suspenso bloqueia novo vínculo e deve ser reativado
  const pessoaIdsJaVinculadasAoServico = useMemo(() => {
    if (!servicoSelecionadoId) return new Set<number>();
    const ids = new Set<number>();
    Object.values(vinculosPorPessoa).forEach((lista) => {
      lista.forEach((v) => {
        if (v.servicoId === servicoSelecionadoId && (v.status === "ATIVO" || v.status === "SUSPENSO")) {
          ids.add(v.pessoaId);
        }
      });
    });
    return ids;
  }, [vinculosPorPessoa, servicoSelecionadoId]);

  const membrosDisponiveis = useMemo(
    () => membros.filter((m) => !pessoaIdsJaVinculadasAoServico.has(m.id!)),
    [membros, pessoaIdsJaVinculadasAoServico]
  );

  function togglePessoaVincular(pessoaId: number) {
    setPessoaIdsParaVincular((prev) => {
      const novo = new Set(prev);
      if (novo.has(pessoaId)) novo.delete(pessoaId);
      else novo.add(pessoaId);
      return novo;
    });
  }

  function selecionarServico(servicoId: number) {
    setServicoSelecionadoId(servicoId);
    setPessoaIdsParaVincular(new Set());
  }

  function iniciarDesligamento(vinculoId: number) {
    setVinculoIdParaDesligar(vinculoId);
    setEtapa("confirmarDesligamento");
  }

  function cancelarDesligamento() {
    setVinculoIdParaDesligar(null);
    setEtapa("lista");
    setMotivoSaida("");
  }

  async function confirmarVinculo() {
    if (!servicoSelecionadoId || pessoaIdsParaVincular.size === 0) return;
    try {
      setSubmitting(true);
      setErro(null);
      await vinculoServicoService.vincularEmLote({
        servicoId: servicoSelecionadoId,
        pessoaIds: Array.from(pessoaIdsParaVincular),
      });
      setSucesso(`${pessoaIdsParaVincular.size} pessoa(s) vinculada(s) com sucesso`);
      setServicoSelecionadoId(null);
      setPessoaIdsParaVincular(new Set());
      await recarregarVinculos();
    } catch (err) {
      setErro(err instanceof Error ? err.message : "Erro ao vincular");
    } finally {
      setSubmitting(false);
    }
  }

  async function confirmarDesligamento() {
    if (!vinculoIdParaDesligar) return;
    try {
      setSubmitting(true);
      setErro(null);
      await vinculoServicoService.desligar(vinculoIdParaDesligar, {
        motivoSaida: motivoSaida.trim(),
        dataSaida: new Date().toISOString().slice(0, 10),
      });
      setSucesso("Vínculo desligado com sucesso");
      cancelarDesligamento();
      await recarregarVinculos();
    } catch (err) {
      setErro(err instanceof Error ? err.message : "Erro ao desligar vínculo");
    } finally {
      setSubmitting(false);
    }
  }

  function iniciarSuspensao(vinculoId: number) {
    setVinculoIdParaSuspender(vinculoId);
    setEtapa("confirmarSuspensao");
  }

  function cancelarSuspensao() {
    setVinculoIdParaSuspender(null);
    setEtapa("lista");
  }

  async function confirmarSuspensao() {
    if (!vinculoIdParaSuspender) return;
    try {
      setSubmitting(true);
      setErro(null);
      setMensagem(null);
      await vinculoServicoService.suspender(vinculoIdParaSuspender);
      setMensagem("Vínculo suspenso com sucesso");
      cancelarSuspensao();
      await recarregarVinculos();
    } catch (err) {
      setErro(err instanceof Error ? err.message : "Erro ao suspender vínculo");
    } finally {
      setSubmitting(false);
    }
  }

  async function reativarVinculo(vinculoId: number) {
    try {
      setSubmitting(true);
      setErro(null);
      setMensagem(null);
      await vinculoServicoService.reativar(vinculoId);
      setMensagem("Vínculo reativado com sucesso");
      await recarregarVinculos();
    } catch (err) {
      setErro(err instanceof Error ? err.message : "Erro ao reativar vínculo");
    } finally {
      setSubmitting(false);
    }
  }

  return {
    membros,
    vinculosAtivos,
    vinculosSuspensos,
    iniciarSuspensao,
    cancelarSuspensao,
    confirmarSuspensao,
    reativarVinculo,
    mensagem,
    vinculosPorPessoa,
    loadingVinculos,
    servicosAtivos,
    loadingServicos,
    servicoSelecionadoId,
    selecionarServico,
    membrosDisponiveis,
    pessoaIdsParaVincular,
    togglePessoaVincular,
    etapa,
    motivoSaida,
    setMotivoSaida,
    vinculoIdParaDesligar,
    iniciarDesligamento,
    cancelarDesligamento,
    confirmarVinculo,
    confirmarDesligamento,
    submitting,
    erro,
    sucesso,
  };
}
