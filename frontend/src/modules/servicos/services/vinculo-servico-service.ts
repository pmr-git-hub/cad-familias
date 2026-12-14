// modules/servicos/services/vinculo-servico-service.ts

import { api } from "@/lib/api";
import type {
  VinculoPessoaServicoLoteDTO,
  VinculoLoteResposta,
  VinculoComGestacaoResposta,
  VinculoPessoaServico,
  VinculoDesligamentoRequest,
} from "../types/vinculo-servico";

const BASE = "/api/vinculos-servico";

export interface VinculoPessoaServicoRequest {
  pessoaId: number;
  servicoId: number;
  dataEntrada?: string;
}

export const vinculoServicoService = {
  vincular(data: VinculoPessoaServicoRequest): Promise<VinculoComGestacaoResposta> {
    return api<VinculoComGestacaoResposta>(BASE, { method: "POST", body: data });
  },

  vincularEmLote(data: VinculoPessoaServicoLoteDTO): Promise<VinculoLoteResposta> {
    return api<VinculoLoteResposta>(`${BASE}/lote`, { method: "POST", body: data });
  },

  buscarPorId(id: number): Promise<VinculoPessoaServico> {
    return api<VinculoPessoaServico>(`${BASE}/${id}`);
  },

  listarPorPessoa(pessoaId: number): Promise<VinculoPessoaServico[]> {
    return api<VinculoPessoaServico[]>(`${BASE}/pessoa/${pessoaId}`);
  },

  listarAtivosPorPessoa(pessoaId: number): Promise<VinculoPessoaServico[]> {
    return api<VinculoPessoaServico[]>(`${BASE}/pessoa/${pessoaId}/ativos`);
  },

  listarPorServico(servicoId: number): Promise<VinculoPessoaServico[]> {
    return api<VinculoPessoaServico[]>(`${BASE}/servico/${servicoId}`);
  },

  listarAtivosPorServico(servicoId: number): Promise<VinculoPessoaServico[]> {
    return api<VinculoPessoaServico[]>(`${BASE}/servico/${servicoId}/ativos`);
  },

  desligar(
    vinculoId: number,
    data: VinculoDesligamentoRequest
  ): Promise<VinculoPessoaServico> {
    return api<VinculoPessoaServico>(`${BASE}/${vinculoId}/desligar`, {
      method: "PATCH",
      body: data,
    });
  },

  suspender(vinculoId: number): Promise<VinculoPessoaServico> {
    return api<VinculoPessoaServico>(`${BASE}/${vinculoId}/suspender`, { method: "PATCH" });
  },

  reativar(vinculoId: number): Promise<VinculoPessoaServico> {
    return api<VinculoPessoaServico>(`${BASE}/${vinculoId}/reativar`, { method: "PATCH" });
  },

  async desligarEmLote(
    vinculoIds: number[],
    data: VinculoDesligamentoRequest
  ): Promise<{
    sucesso: { vinculoId: number }[];
    falhas: { vinculoId: number; motivo: string }[];
  }> {
    const resultados = await Promise.allSettled(
      vinculoIds.map((id) => vinculoServicoService.desligar(id, data))
    );

    const sucesso: { vinculoId: number }[] = [];
    const falhas: { vinculoId: number; motivo: string }[] = [];

    resultados.forEach((r, idx) => {
      const vinculoId = vinculoIds[idx];
      if (r.status === "fulfilled") {
        sucesso.push({ vinculoId });
      } else {
        falhas.push({
          vinculoId,
          motivo: r.reason instanceof Error ? r.reason.message : "Erro ao desligar",
        });
      }
    });

    return { sucesso, falhas };
  },
};
