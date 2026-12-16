// src/app/(painel)/familias/[id]/servicos/page.tsx

"use client";

import { useState, useMemo } from "react";
import { useParams } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { familiaService } from "@/modules/familias/services/familia-service";
import { useVincularServicosFamilia } from "@/modules/servicos/hooks/use-vincular-servicos-familia";
import { FamiliaModalVincularServicos } from "@/modules/servicos/components/familia-modal-vincular-servicos";
import { Button } from "@/components/ui/button";
import { formatarData } from "@/lib/formatacao";
import { Briefcase, Loader2 } from "lucide-react";

interface VinculoComPessoa {
  vinculoId: number;
  pessoaId: number;
  pessoaNome: string;
  dataEntrada: string;
}

interface ServicoAgrupado {
  servicoId: number;
  servicoNome: string;
  vinculos: VinculoComPessoa[];
}

export default function ServicosFamiliaPage() {
  const { id } = useParams<{ id: string }>();
  const [modalOpen, setModalOpen] = useState(false);

  const { data: familia, isLoading } = useQuery({
    queryKey: ["familia", Number(id)],
    queryFn: () => familiaService.buscarPorId(Number(id)),
    enabled: !!id,
  });

  // ⬅️ ÚNICA instância do hook — compartilhada entre página e modal
  const vincular = useVincularServicosFamilia(familia ?? null, true);
  const { membros, vinculosPorPessoa, loadingVinculos, iniciarDesligamento } = vincular;

  const servicosAgrupados: ServicoAgrupado[] = useMemo(() => {
    const mapa = new Map<number, ServicoAgrupado>();

    membros.forEach((membro) => {
      const vinculos = vinculosPorPessoa[membro.id!] ?? [];
      vinculos
        .filter((v) => v.status === "ATIVO")
        .forEach((v) => {
          if (!mapa.has(v.servicoId)) {
            mapa.set(v.servicoId, {
              servicoId: v.servicoId,
              servicoNome: v.servicoNome,
              vinculos: [],
            });
          }
          mapa.get(v.servicoId)!.vinculos.push({
            vinculoId: v.id,
            pessoaId: membro.id!,
            pessoaNome: membro.nome!,
            dataEntrada: v.dataEntrada,
          });
        });
    });

    return Array.from(mapa.values());
  }, [membros, vinculosPorPessoa]);

  if (isLoading) {
    return (
      <div className="flex justify-center py-10">
        <Loader2 className="h-6 w-6 animate-spin text-gray-400" />
      </div>
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h2 className="text-base font-semibold text-gray-900">Serviços vinculados</h2>
        <Button onClick={() => setModalOpen(true)} className="gap-2">
          <Briefcase className="h-4 w-4" />
          Vincular a serviço
        </Button>
      </div>

      {loadingVinculos ? (
        <div className="flex justify-center py-6">
          <Loader2 className="h-5 w-5 animate-spin text-gray-400" />
        </div>
      ) : servicosAgrupados.length === 0 ? (
        <div className="rounded-lg border border-gray-100 bg-white p-6 text-center">
          <p className="text-sm text-gray-400">Nenhum membro da família está vinculado a serviços.</p>
        </div>
      ) : (
        <div className="space-y-3">
          {servicosAgrupados.map((servico) => (
            <div key={servico.servicoId} className="rounded-lg border border-gray-100 bg-white p-4">
              <p className="text-sm font-medium text-gray-900 mb-2">{servico.servicoNome}</p>

              <div className="space-y-1.5">
                {servico.vinculos.map((v) => (
                  <div
                    key={v.vinculoId}
                    className="flex items-center justify-between rounded-lg border border-gray-100 px-3 py-2 text-sm"
                  >
                    <div>
                      <span className="font-medium text-gray-900">{v.pessoaNome}</span>
                      <span className="ml-2 rounded-full bg-green-100 px-2 py-0.5 text-[11px] font-medium text-green-700">
                        ATIVO
                      </span>
                      <span className="ml-2 text-xs text-gray-400">
                        desde {formatarData(v.dataEntrada)}
                      </span>
                    </div>

                    <button
                      onClick={() => { iniciarDesligamento(v.vinculoId); setModalOpen(true); }}
                      className="text-xs text-red-600 hover:underline cursor-pointer"
                    >
                      Desligar
                    </button>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      <FamiliaModalVincularServicos
        familia={familia ?? null}
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        vincular={vincular}
      />
    </div>
  );
}
