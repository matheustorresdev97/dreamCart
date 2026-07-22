import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { useCategories } from '@/features/categories/hooks'
import { imageDownloadUrl } from '@/features/images/api'
import { colors, formatBRL } from '@/lib/theme'
import { useProducts, useProductsByCategory, useProductsByName } from '../hooks'

function chipStyle(active: boolean): React.CSSProperties {
  return {
    padding: '9px 18px',
    borderRadius: 20,
    border: active ? 'none' : `1px solid ${colors.border}`,
    background: active ? colors.navy : colors.card,
    color: active ? 'white' : colors.text,
    fontSize: 13.5,
    fontWeight: 600,
    whiteSpace: 'nowrap',
  }
}

export function CatalogPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const query = searchParams.get('q') ?? ''
  const categoryId = searchParams.get('categoria') ? Number(searchParams.get('categoria')) : null
  const [page, setPage] = useState(0)

  useEffect(() => setPage(0), [query, categoryId])

  const { data: categoriesPage } = useCategories({ size: 50 })
  const categories = categoriesPage?.content ?? []

  const hasCategory = categoryId !== null
  const hasQuery = !hasCategory && query.trim().length > 0

  const byCategory = useProductsByCategory(categoryId ?? Number.NaN, { page }, { enabled: hasCategory })
  const byName = useProductsByName(query, { page }, { enabled: hasQuery })
  const all = useProducts({ page }, { enabled: !hasCategory && !hasQuery })

  const active = categoryId !== null ? byCategory : query.trim() ? byName : all
  const products = active.data?.content ?? []
  const totalPages = active.data?.page.totalPages ?? 0

  function setCategoryFilter(id: number | null) {
    const params = new URLSearchParams(searchParams)
    if (id === null) params.delete('categoria')
    else params.set('categoria', String(id))
    setSearchParams(params)
  }

  const heading = categoryId !== null ? categories.find((c) => c.id === categoryId)?.name ?? 'Produtos' : 'Todos os produtos'

  return (
    <div>
      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '20px 40px 0', display: 'flex', gap: 10, overflowX: 'auto' }}>
        <Button variant="ghost" onClick={() => setCategoryFilter(null)} style={chipStyle(categoryId === null)}>
          Tudo
        </Button>
        {categories.map((cat) => (
          <Button
            key={cat.id}
            variant="ghost"
            onClick={() => setCategoryFilter(cat.id)}
            style={chipStyle(cat.id === categoryId)}
          >
            {cat.name}
          </Button>
        ))}
      </div>

      <div style={{ maxWidth: 1360, margin: '24px auto 0', padding: '0 40px' }}>
        <div
          style={{
            background: `linear-gradient(120deg, ${colors.accent}, ${colors.accentSoft})`,
            borderRadius: 16,
            padding: '36px 44px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            color: colors.accentText,
          }}
        >
          <div>
            <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 28, marginBottom: 8 }}>
              Ofertas da semana
            </div>
            <div style={{ fontSize: 14.5, opacity: 0.85 }}>
              Frete grátis em compras acima de R$ 299 · catálogo público, sem login
            </div>
          </div>
          <div
            style={{
              width: 180,
              height: 90,
              borderRadius: 10,
              background:
                'repeating-linear-gradient(135deg, oklch(0.97 0.01 55 / 0.5), oklch(0.97 0.01 55 / 0.5) 10px, transparent 10px, transparent 20px)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontFamily: 'monospace',
              fontSize: 11,
            }}
          >
            banner promo
          </div>
        </div>
      </div>

      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '32px 40px 56px' }}>
        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 22, marginBottom: 20 }}>
          {heading}
        </div>

        {active.isLoading && <div style={{ color: colors.muted, fontSize: 14 }}>Carregando produtos...</div>}
        {!active.isLoading && active.isError && (
          <div style={{ color: colors.danger, fontSize: 14 }}>Não foi possível carregar os produtos.</div>
        )}

        {!active.isLoading && !active.isError && products.length === 0 && (
          <div style={{ color: colors.muted, fontSize: 14 }}>Nenhum produto encontrado.</div>
        )}

        {products.length > 0 && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill,minmax(240px,1fr))', gap: 20 }}>
            {products.map((p) => (
              <div
                key={p.id}
                onClick={() => navigate(`/produtos/${p.id}`)}
                style={{
                  cursor: 'pointer',
                  background: colors.card,
                  border: `1px solid ${colors.border}`,
                  borderRadius: 12,
                  overflow: 'hidden',
                }}
              >
                <div
                  style={{
                    position: 'relative',
                    aspectRatio: '4/3',
                    background: p.imageIds.length
                      ? undefined
                      : `repeating-linear-gradient(135deg, ${colors.imgPlaceholderA}, ${colors.imgPlaceholderA} 10px, ${colors.imgPlaceholderB} 10px, ${colors.imgPlaceholderB} 20px)`,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    fontFamily: 'monospace',
                    fontSize: 11,
                    color: colors.muted,
                  }}
                >
                  {p.imageIds.length ? (
                    <img
                      src={imageDownloadUrl(p.imageIds[0])}
                      alt={p.name}
                      style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                    />
                  ) : (
                    'foto do produto'
                  )}
                  {p.inventory <= 5 && (
                    <div
                      style={{
                        position: 'absolute',
                        top: 10,
                        left: 10,
                        background: colors.accent,
                        color: colors.accentText,
                        fontSize: 10.5,
                        fontWeight: 800,
                        padding: '4px 9px',
                        borderRadius: 20,
                      }}
                    >
                      últimas unid.
                    </div>
                  )}
                </div>
                <div style={{ padding: '14px 16px' }}>
                  <div style={{ fontSize: 11, color: colors.muted, textTransform: 'uppercase', letterSpacing: '0.03em' }}>
                    {p.brand}
                  </div>
                  <div style={{ fontWeight: 700, fontSize: 15.5, margin: '4px 0 6px' }}>{p.name}</div>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div style={{ fontWeight: 800, fontSize: 16.5 }}>{formatBRL(p.price)}</div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        {totalPages > 1 && (
          <div style={{ display: 'flex', justifyContent: 'center', gap: 12, marginTop: 32 }}>
            <Button
              variant="outline"
              disabled={page === 0}
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              style={{ padding: '8px 16px', border: `1px solid ${colors.border}`, borderRadius: 8, background: 'none' }}
            >
              Anterior
            </Button>
            <div style={{ fontSize: 13.5, color: colors.muted, alignSelf: 'center' }}>
              Página {page + 1} de {totalPages}
            </div>
            <Button
              variant="outline"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((p) => p + 1)}
              style={{ padding: '8px 16px', border: `1px solid ${colors.border}`, borderRadius: 8, background: 'none' }}
            >
              Próxima
            </Button>
          </div>
        )}
      </div>
    </div>
  )
}
