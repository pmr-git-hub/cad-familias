// modules/servicos/components/familia-modal-vincular-servicos.tsx

"use client";

import { useEffect } from "react";
import { Briefcase, AlertTriangle, Loader2, UserPlus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";
import type { FamiliaDTO } from "../../familias/types/familia";
import type { useVincularServicosFamilia } from "../hooks/use-vincular-servicos-familia";
import { formatarData } from "@/lib/formatacao";

interface Props {
  familia: FamiliaDTO | null;
  open: boolean;
  onClose: () => void;
  vincular: ReturnType<typeof useVincularServicosFamilia>;
}

export function FamiliaModalVincularServicos({ familia, open, onClose, vincular }: Props) {
  const {
    vinculosAtivos,
    vinculosSuspensos,
    iniciarSuspensao,
    cancelarSuspensao,
    confirmarSuspensao,
    reativarVinculo,
    iniciarDesligamento,
    mensagem,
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
    cancelarDesligamento,
    confirmarVinculo,
    confirmarDesligamento,
    submitting,
    erro,
    sucesso,
  } = vincular;

  // Fecha o modal imediatamente ao ter sucesso — toast cuida do feedback
  useEffect(() => {
    if (!sucesso) return;
    toast.success(sucesso);
    onClose();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [sucesso]);

  if (!open || !familia) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
      <div className="w-full max-w-lg rounded-xl bg-white shadow-lg max-h-[85vh] flex flex-col">
        <div className="flex items-center justify-between border-b border-gray-100 px-6 py-4">
          <div className="flex items-center gap-2">
            <Briefcase className="h-5 w-5 text-gray-500" />
            <h2 className="text-lg font-semibold text-gray-900">Vincular a um serviço</h2>
          </div>
          <button
            onClick={onClose}
            className="rounded-lg p-1 text-gray-400 hover:bg-gray-100 hover:text-gray-600 cursor-pointer"
          >
            ✕
          </button>
        </div>

        <div className="flex-1 overflow-y-auto px-6 py-4 space-y-5">
          {erro && (
            <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
              {erro}
            </div>
          )}

          {mensagem && (
            <div className="rounded-lg border border-green-200 bg-green-50 p-3 text-sm text-green-700">
              {mensagem}
            </div>
          )}

          {etapa === "confirmarSuspensao" ? (
            <div className="rounded-lg border border-amber-200 bg-amber-50 p-3">
              <p className="flex items-center gap-2 text-sm font-medium text-amber-700">
                <AlertTriangle className="h-4 w-4" />
                Suspender vínculo
              </p>
              <p className="mt-2 text-xs text-amber-700">
                O vínculo fica suspenso e pode ser reativado depois. Enquanto estiver
                suspenso, ele bloqueia a criação de um novo vínculo para a mesma pessoa
                neste serviço.
              </p>
            </div>
          ) : etapa === "confirmarDesligamento" ? (
            <div className="space-y-4">
              <div className="rounded-lg border border-amber-200 bg-amber-50 p-3">
                <p className="flex items-center gap-2 text-sm font-medium text-amber-700">
                  <AlertTriangle className="h-4 w-4" />
                  Confirmar desligamento do vínculo
                </p>
                <p className="mt-2 text-xs text-amber-700">
                  O histórico de atendimento será mantido. Apenas o vínculo ativo será encerrado.
                </p>
              </div>

              <div>
                <label className="text-sm font-medium text-gray-700">Motivo da saída</label>
                <textarea
                  value={motivoSaida}
                  onChange={(e) => setMotivoSaida(e.target.value)}
                  placeholder="Descreva o motivo do desligamento..."
                  rows={3}
                  autoFocus
                  className="mt-1 w-full rounded-lg border border-gray-200 px-3 py-2 text-sm text-gray-900 placeholder:text-gray-400 focus:border-gray-400 focus:outline-none resize-none"
                />
              </div>
            </div>
          ) : (
            <>
              {vinculosAtivos.length > 0 && (
                <div className="space-y-2">
                  <p className="text-sm font-medium text-gray-700">
                    Vínculos ativos ({vinculosAtivos.length})
                  </p>
                  <div className="space-y-1 max-h-48 overflow-y-auto">
                    {vinculosAtivos.map((v) => (
                      <div
                        key={v.id}
                        className="flex items-center gap-3 rounded-lg border border-gray-100 p-3"
                      >
                        <div className="flex-1">
                          <p className="text-sm font-medium text-gray-900">{v.pessoaNome}</p>
                          <p className="text-xs text-gray-500">
                            {v.servicoNome} · desde {formatarData(v.dataEntrada)}
                          </p>
                        </div>
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={submitting}
                          onClick={() => iniciarSuspensao(v.id)}
                          className="text-amber-700 hover:text-amber-800"
                        >
                          Suspender
                        </Button>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {vinculosSuspensos.length > 0 && (
                <div className="space-y-2">
                  <p className="text-sm font-medium text-gray-700">
                    Vínculos suspensos ({vinculosSuspensos.length})
                  </p>
                  <p className="text-xs text-gray-500">
                    Vínculo suspenso bloqueia a criação de um novo: reative para retomar o
                    atendimento ou encerre para liberar um novo vínculo.
                  </p>
                  <div className="space-y-1 max-h-48 overflow-y-auto">
                    {vinculosSuspensos.map((v) => (
                      <div
                        key={v.id}
                        className="flex items-center gap-3 rounded-lg border border-amber-200 bg-amber-50 p-3"
                      >
                        <div className="flex-1">
                          <p className="text-sm font-medium text-gray-900">{v.pessoaNome}</p>
                          <p className="text-xs text-gray-500">
                            {v.servicoNome} · desde {formatarData(v.dataEntrada)} ·{" "}
                            <span className="font-medium text-amber-700">Suspenso</span>
                          </p>
                        </div>
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={submitting}
                          onClick={() => void reativarVinculo(v.id)}
                        >
                          Reativar
                        </Button>
                        <Button
                          variant="outline"
                          size="sm"
                          disabled={submitting}
                          onClick={() => iniciarDesligamento(v.id)}
                          className="text-red-600 hover:text-red-700"
                        >
                          Encerrar
                        </Button>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              <div>
                <label className="text-sm font-medium text-gray-700">Serviço</label>
                {loadingServicos ? (
                  <div className="flex justify-center py-4">
                    <Loader2 className="h-5 w-5 animate-spin text-gray-400" />
                  </div>
                ) : (
                  <select
                    className="mt-1 w-full rounded-lg border border-gray-200 px-3 py-2 text-sm text-gray-900 focus:border-gray-400 focus:outline-none"
                    value={servicoSelecionadoId ?? ""}
                    onChange={(e) => selecionarServico(Number(e.target.value))}
                  >
                    <option value="">Selecione o serviço</option>
                    {servicosAtivos.map((s) => (
                      <option key={s.id} value={s.id}>{s.nome}</option>
                    ))}
                  </select>
                )}
              </div>

              {servicoSelecionadoId && (
                <div className="space-y-2">
                  <p className="text-sm font-medium text-gray-700">
                    Selecione os membros a vincular
                  </p>

                  {membrosDisponiveis.length === 0 ? (
                    <p className="text-sm text-gray-500 py-2">
                      Todos os membros já estão vinculados a este serviço.
                    </p>
                  ) : (
                    <div className="space-y-1 max-h-56 overflow-y-auto">
                      {membrosDisponiveis.map((pessoa) => {
                        const selecionado = pessoaIdsParaVincular.has(pessoa.id!);
                        return (
                          <label
                            key={pessoa.id}
                            className={`flex items-center gap-3 rounded-lg border p-3 cursor-pointer transition-colors ${
                              selecionado
                                ? "border-green-200 bg-green-50"
                                : "border-gray-100 hover:bg-gray-50"
                            }`}
                          >
                            <input
                              type="checkbox"
                              checked={selecionado}
                              onChange={() => togglePessoaVincular(pessoa.id!)}
                              className="h-4 w-4 rounded border-gray-300"
                            />
                            <div className="flex-1">
                              <p className="text-sm font-medium text-gray-900">{pessoa.nome}</p>
                              <p className="text-xs text-gray-500">
                                {pessoa.referencia ? "Responsável" : pessoa.parentesco}
                              </p>
                            </div>
                            {selecionado && (
                              <span className="flex items-center gap-1 text-xs font-medium text-green-600">
                                <UserPlus className="h-3.5 w-3.5" />
                                Vincular
                              </span>
                            )}
                          </label>
                        );
                      })}
                    </div>
                  )}
                </div>
              )}
            </>
          )}
        </div>

        <div className="flex items-center justify-end gap-2 border-t border-gray-100 px-6 py-4">
          {etapa === "confirmarSuspensao" ? (
            <>
              <Button variant="outline" onClick={cancelarSuspensao} disabled={submitting}>
                Voltar
              </Button>
              <Button
                onClick={() => void confirmarSuspensao()}
                disabled={submitting}
                className="gap-2"
              >
                {submitting && <Loader2 className="h-4 w-4 animate-spin" />}
                Confirmar suspensão
              </Button>
            </>
          ) : etapa === "confirmarDesligamento" ? (
            <>
              <Button variant="outline" onClick={cancelarDesligamento} disabled={submitting}>
                Voltar
              </Button>
              <Button
                onClick={confirmarDesligamento}
                disabled={submitting || motivoSaida.trim() === ""}
                className="gap-2"
              >
                {submitting && <Loader2 className="h-4 w-4 animate-spin" />}
                Confirmar desligamento
              </Button>
            </>
          ) : (
            <>
              <Button variant="outline" onClick={onClose} disabled={submitting}>
                Fechar
              </Button>
              <Button
                onClick={confirmarVinculo}
                disabled={submitting || !servicoSelecionadoId || pessoaIdsParaVincular.size === 0}
                className="gap-2"
              >
                {submitting && <Loader2 className="h-4 w-4 animate-spin" />}
                Vincular {pessoaIdsParaVincular.size > 0 ? `(${pessoaIdsParaVincular.size})` : ""}
              </Button>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
