import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import "../../src/main/resources/static/styles.css";
import "./react.css";

const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const storefrontUrl = import.meta.env.VITE_STOREFRONT_URL || "http://localhost:8081/";
const adminUrl = import.meta.env.VITE_ADMIN_URL || "http://localhost:8082/";
const internalUrl = import.meta.env.VITE_INTERNAL_URL || "http://localhost:8083/";
const defaultSiteProfile = {
  nomeProduto: "VieiraFood",
  slogan: "SABOR QUE REÚNE",
  tituloDestaque: "Hoje combina com comida boa.",
  textoDestaque: "Escolha seus favoritos e receba um pedido preparado com carinho.",
  tituloSobre: "Comida de verdade, feita na hora.",
  textoSobre: "Ingredientes escolhidos com cuidado e uma cozinha pronta para receber você.",
  logoUrl: null
};

const orderStatuses = [
  ["NOVO", "Novo"],
  ["CONFIRMADO", "Confirmado"],
  ["EM_PREPARO", "Em preparo"],
  ["PRONTO", "Pronto"],
  ["SAIU_PARA_ENTREGA", "Saiu para entrega"],
  ["ENTREGUE", "Entregue"],
  ["CANCELADO", "Cancelado"]
];

const statusNames = Object.fromEntries(orderStatuses);

function money(value) {
  return currency.format(Number(value));
}

async function getCsrfHeaders() {
  const response = await fetch("/api/csrf");
  if (!response.ok) throw new Error("Não foi possível iniciar uma sessão segura.");
  const csrf = await response.json();
  return { [csrf.headerName]: csrf.token };
}

function Brand({ management = false, profile = defaultSiteProfile, className = "", href }) {
  return (
    <a className={`brand ${className}`.trim()} href={href || (management ? storefrontUrl : "/")} aria-label={`${profile.nomeProduto}, início`}>
      <span className={`brand-mark${profile.logoUrl ? " has-image" : ""}`}>
        {profile.logoUrl ? <img src={profile.logoUrl} alt="" /> : profile.nomeProduto.slice(0, 1).toUpperCase()}
      </span>
      <span className="brand-name">{profile.nomeProduto}<small>{management ? "PAINEL DA EQUIPE" : profile.slogan}</small></span>
    </a>
  );
}

function Header({ profile }) {
  return (
    <header className="site-header">
      <Brand profile={profile} />
      <nav className="main-nav" aria-label="Navegação principal">
        <a href="#cardapio">Cardápio</a>
        <a href="#sobre">Nossa cozinha</a>
      </nav>
      <a className="header-order" href="#pedido">Seu pedido <span aria-hidden="true">↗</span></a>
    </header>
  );
}

function Hero({ profile }) {
  return (
    <section className="hero">
      <div className="hero-copy">
        <p className="eyebrow"><span className="eyebrow-dot" /> {profile.slogan}</p>
        <h1>{profile.tituloDestaque}</h1>
        <p className="hero-description">{profile.textoDestaque}</p>
        <a className="primary-button" href="#cardapio">Explorar o cardápio <span aria-hidden="true">↓</span></a>
        <div className="hero-note"><span className="note-stars">★★★★★</span><span>Preparado com carinho, sempre.</span></div>
      </div>
      <div className="hero-art" role="img" aria-label="Pizza artesanal recém-saída do forno">
        <div className="art-circle" />
        <div className="art-label"><span>{profile.nomeProduto}</span><b>{profile.slogan}</b></div>
        <div className="food-emoji" aria-hidden="true">🍕</div>
        <span className="art-spark spark-one">✳</span><span className="art-spark spark-two">✦</span>
        <div className="art-caption"><span>01</span> SABOR QUE REÚNE</div>
      </div>
    </section>
  );
}

function Menu({ products, category, onCategoryChange, loading, error }) {
  const [cart, setCart] = useState([]);
  const categories = ["Todos", ...new Set(products.map(product => product.categoria))];
  const visibleProducts = category === "Todos"
    ? products
    : products.filter(product => product.categoria === category);

  function changeQuantity(product, amount) {
    setCart(current => {
      const existing = current.find(item => item.product.id === product.id);
      if (!existing && amount > 0) return [...current, { product, quantity: amount }];
      return current
        .map(item => item.product.id === product.id ? { ...item, quantity: item.quantity + amount } : item)
        .filter(item => item.quantity > 0);
    });
  }

  return (
    <section className="menu-section" id="cardapio">
      <div className="section-heading">
        <div><p className="eyebrow">ESCOLHA SEM PRESSA</p><h2>Nosso cardápio<span>.</span></h2></div>
        <p>Seu próximo favorito está<br />logo aqui.</p>
      </div>
      <div className="menu-layout">
        <div className="menu-main">
          <div className="category-list" aria-label="Categorias do cardápio">
            {categories.map(name => (
              <button
                className={`category-chip${category === name ? " active" : ""}`}
                type="button"
                aria-pressed={category === name}
                key={name}
                onClick={() => onCategoryChange(name)}
              >
                {name}
              </button>
            ))}
          </div>
          <div className="product-grid" aria-live="polite">
            {loading && <p className="loading-message">Preparando o cardápio...</p>}
            {!loading && error && <p className="empty-menu">{error}</p>}
            {!loading && !error && visibleProducts.length === 0 && <p className="empty-menu">Nenhum item disponível nesta categoria.</p>}
            {!loading && !error && visibleProducts.map(product => (
              <article className="product-card" key={product.id}>
                {product.imagemUrl && <img className="product-photo" src={product.imagemUrl} alt="" loading="lazy" />}
                <div>
                  <p className="product-category">{product.categoria}</p>
                  <h3>{product.nome}</h3>
                  <p className="product-description">{product.descricao}</p>
                  <span className="product-price">{money(product.preco)}</span>
                </div>
                <button className="add-button" type="button" aria-label={`Adicionar ${product.nome} ao pedido`} onClick={() => changeQuantity(product, 1)}>+</button>
              </article>
            ))}
          </div>
        </div>
        <Cart cart={cart} onChangeQuantity={changeQuantity} onClearCart={() => setCart([])} />
      </div>
    </section>
  );
}

function Cart({ cart, onChangeQuantity, onClearCart }) {
  const [message, setMessage] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [order, setOrder] = useState(null);
  const [fulfillment, setFulfillment] = useState("DELIVERY");
  const count = cart.reduce((total, item) => total + item.quantity, 0);
  const total = cart.reduce((sum, item) => sum + item.product.preco * item.quantity, 0);

  useEffect(() => {
    if (!order || ["ENTREGUE", "CANCELADO"].includes(order.status)) return undefined;
    let timer;
    let cancelled = false;
    const refreshStatus = async () => {
      try {
        const response = await fetch(`/api/orders/${order.id}/status`);
        if (response.ok) {
          const currentStatus = await response.json();
          if (!cancelled) {
            setOrder(current => current?.id === order.id ? { ...current, status: currentStatus.status } : current);
          }
        }
      } catch {
        // A próxima tentativa mantém a tela útil mesmo se a rede oscilar.
      }
      if (!cancelled) timer = window.setTimeout(refreshStatus, 15000);
    };
    timer = window.setTimeout(refreshStatus, 15000);
    return () => {
      cancelled = true;
      window.clearTimeout(timer);
    };
  }, [order]);

  async function submitOrder(event) {
    event.preventDefault();
    const formElement = event.currentTarget;
    setMessage("");
    if (cart.length === 0) {
      setMessage("Adicione pelo menos um item antes de enviar.");
      return;
    }

    const form = new FormData(event.currentTarget);
    const payload = {
      nomeCliente: form.get("nomeCliente"),
      telefone: form.get("telefone"),
      tipoEntrega: form.get("tipoEntrega"),
      endereco: form.get("endereco"),
      observacoes: form.get("observacoes"),
      itens: cart.map(item => ({ produtoId: item.product.id, quantidade: item.quantity }))
    };

    setSubmitting(true);
    try {
      const response = await fetch("/api/orders", {
        method: "POST",
        headers: { "Content-Type": "application/json", ...await getCsrfHeaders() },
        body: JSON.stringify(payload)
      });
      const result = await response.json();
      if (!response.ok) throw new Error(result.detail || result.message || "Não foi possível enviar seu pedido.");
      setOrder(result);
      onClearCart();
      formElement.reset();
      setFulfillment("DELIVERY");
    } catch (error) {
      setMessage(error.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <aside className="cart-panel" id="pedido">
        <div className="cart-heading">
          <div><p className="eyebrow">SUA ESCOLHA</p><h3>Seu pedido <span>{count}</span></h3></div>
          <span className="cart-icon" aria-hidden="true">🛍</span>
        </div>
        <div className="cart-items">
          {cart.length === 0 && <p className="empty-cart">Ainda está vazio por aqui.<br />Que tal escolher algo gostoso?</p>}
          {cart.map(item => (
            <div className="cart-item" key={item.product.id}>
              <div><div className="cart-item-name">{item.product.nome}</div><div className="cart-item-price">{money(item.product.preco * item.quantity)}</div></div>
              <div className="quantity-control">
                <button type="button" aria-label={`Remover uma unidade de ${item.product.nome}`} onClick={() => onChangeQuantity(item.product, -1)}>−</button>
                <span>{item.quantity}</span>
                <button type="button" aria-label={`Adicionar uma unidade de ${item.product.nome}`} onClick={() => onChangeQuantity(item.product, 1)}>+</button>
              </div>
            </div>
          ))}
        </div>
        <div className="cart-total"><span>Total dos itens</span><strong>{money(total)}</strong></div>
        <p className="cart-disclaimer">A equipe confirma o frete, se houver, no atendimento.</p>
        <form className="checkout-form" onSubmit={submitOrder}>
          <label>Seu nome<input name="nomeCliente" autoComplete="name" maxLength="100" placeholder="Como podemos te chamar?" required /></label>
          <label>WhatsApp<input name="telefone" type="tel" autoComplete="tel" maxLength="30" placeholder="(11) 99999-9999" required /></label>
          <label>Como prefere receber?
            <select name="tipoEntrega" value={fulfillment} onChange={event => setFulfillment(event.target.value)}>
              <option value="DELIVERY">Receber em casa</option>
              <option value="RETIRADA">Retirar no local</option>
            </select>
          </label>
          {fulfillment === "DELIVERY" && <label>Endereço<input name="endereco" autoComplete="street-address" maxLength="250" placeholder="Rua, número e complemento" required /></label>}
          <label>Observações <span className="optional">(opcional)</span><textarea name="observacoes" maxLength="500" rows="2" placeholder="Algum detalhe para a cozinha?" /></label>
          <button className="checkout-button" type="submit" disabled={submitting}>{submitting ? "Enviando..." : <>Enviar pedido <span aria-hidden="true">→</span></>}</button>
          <p className="form-message" role="status">{message}</p>
        </form>
      </aside>
      {order && (
        <section className="success-toast" aria-live="polite">
          <button className="toast-close" type="button" aria-label="Fechar" onClick={() => setOrder(null)}>×</button>
          <span className="success-check">✓</span><p className="eyebrow">PEDIDO RECEBIDO</p><h3>Já está com a gente!</h3>
          <p>Pedido <b>#{order.id}</b> · {statusNames[order.status] || "Recebido"}</p>
          <p className="toast-total">Total dos itens: {money(order.total)}</p>
        </section>
      )}
    </>
  );
}

function Storefront() {
  const [products, setProducts] = useState([]);
  const [profile, setProfile] = useState(defaultSiteProfile);
  const [category, setCategory] = useState("Todos");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const controller = new AbortController();
    let active = true;
    const timeout = window.setTimeout(() => controller.abort(), 15000);
    fetch("/api/menu", { signal: controller.signal })
      .then(response => {
        if (!response.ok) throw new Error("Não foi possível carregar o cardápio.");
        return response.json();
      })
      .then(menu => {
        if (!Array.isArray(menu)) throw new Error("O servidor retornou um cardápio inválido.");
        if (active) setProducts(menu);
      })
      .catch(cause => {
        if (!active) return;
        setError(controller.signal.aborted
          ? "O servidor demorou para responder. Tente atualizar a página."
          : cause.message);
      })
      .finally(() => {
        window.clearTimeout(timeout);
        if (active) setLoading(false);
      });
    return () => {
      active = false;
      window.clearTimeout(timeout);
      controller.abort();
    };
  }, []);

  useEffect(() => {
    let active = true;
    fetch("/api/site-profile")
      .then(response => {
        if (!response.ok) throw new Error("Não foi possível carregar a identidade da loja.");
        return response.json();
      })
      .then(data => {
        if (active) setProfile({ ...defaultSiteProfile, ...data });
      })
      .catch(error => console.warn("Falha ao carregar o perfil público da loja; mantendo VieiraFood.", error));
    return () => { active = false; };
  }, []);

  useEffect(() => {
    document.title = `${profile.nomeProduto} — peça do seu jeito`;
  }, [profile.nomeProduto]);

  return (
    <>
      <Header profile={profile} />
      <main>
        <Hero profile={profile} />
        <Menu products={products} category={category} onCategoryChange={setCategory} loading={loading} error={error} />
        <section className="about-strip" id="sobre">
          <span className="about-icon">✳</span><p><b>{profile.tituloSobre}</b><br />{profile.textoSobre}</p>
          <span className="about-stamp">BOM<br />DE<br />VERDADE</span>
        </section>
      </main>
      <footer><Brand profile={profile} className="footer-brand" /><p>Produto desenvolvido por <b>Matheus Vieira</b> · <b>VieiraFood</b> · Feito com carinho, servido quentinho.</p><a href={`${adminUrl}gestao.html`}>Acesso da equipe</a></footer>
    </>
  );
}

async function adminRequest(url, options = {}) {
  const method = options.method || "GET";
  const headers = new Headers(options.headers || {});
  if (!["GET", "HEAD", "OPTIONS"].includes(method.toUpperCase())) {
    Object.entries(await getCsrfHeaders()).forEach(([name, value]) => headers.set(name, value));
  }
  const response = await fetch(url, { ...options, headers });
  if (response.status === 401) {
    window.location.assign("/login?expired");
    throw new Error("Sua sessão expirou. Entre novamente.");
  }
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.detail || body.message || "Não foi possível concluir a operação.");
  }
  if (response.status === 204) return null;
  return response.json();
}

function AdminLogin() {
  const [csrf, setCsrf] = useState(null);
  const [error, setError] = useState("");
  const [profile, setProfile] = useState(defaultSiteProfile);
  useEffect(() => {
    getCsrfHeaders().then(headers => {
      const [headerName, token] = Object.entries(headers)[0];
      setCsrf({ headerName, token });
    }).catch(cause => setError(cause.message));
    const params = new URLSearchParams(window.location.search);
    if (params.has("error")) setError("Usuário ou senha não conferem. Verifique os dados e tente novamente.");
    if (params.has("expired")) setError("Sua sessão expirou. Entre novamente para continuar.");
    if (params.has("logout")) setError("Sessão encerrada com segurança.");
    fetch("/api/site-profile")
      .then(response => response.ok ? response.json() : null)
      .then(data => {
        if (data) {
          setProfile({ ...defaultSiteProfile, ...data });
          document.title = `${data.nomeProduto} — Entrar`;
        }
      })
      .catch(error => console.warn("Falha ao carregar o perfil para a tela de login.", error));
  }, []);

  return (
    <main className="login-screen">
      <section className="login-card">
        <Brand management profile={profile} />
        <p className="eyebrow">ÁREA RESTRITA</p>
        <h1>Bom ter você<br /><em>por aqui.</em></h1>
        <p className="login-intro">Entre com sua conta da equipe para acessar as áreas liberadas ao seu perfil.</p>
        {error && <p className="admin-alert" role="alert">{error}</p>}
        <form className="admin-form login-form" method="post" action="/login">
          {csrf && <input type="hidden" name="_csrf" value={csrf.token} />}
          <label>Usuário<input name="username" autoComplete="username" maxLength="80" required autoFocus /></label>
          <label>Senha<input name="password" type="password" autoComplete="current-password" required /></label>
          <button className="admin-primary-button" type="submit" disabled={!csrf}>Entrar no painel <span>→</span></button>
        </form>
        <p className="login-security">Acesso protegido · {profile.nomeProduto}</p>
      </section>
    </main>
  );
}

function AdminOrderCard({ order, busy, onUpdate }) {
  return (
    <article className="order-card">
      <div>
        <div className="order-topline"><h2>Pedido #{order.id}</h2><span className="order-tag">{statusNames[order.status] || order.status}</span><span className="order-time">{new Date(order.criadoEm).toLocaleString("pt-BR")}</span></div>
        <p className="order-detail">{order.nomeCliente} · {order.telefone}</p>
        <p className="order-detail">{order.tipoEntrega === "RETIRADA" ? "Retirada no local" : `Entrega · ${order.endereco || ""}`}</p>
        {order.observacoes && <p className="order-detail">Obs.: {order.observacoes}</p>}
        <ul className="order-items">{order.itens.map((item, index) => <li key={`${order.id}-${index}`}>{item.quantidade}× {item.nomeProduto} · {money(item.subtotal)}</li>)}</ul>
      </div>
      <div className="status-control">
        <label htmlFor={`status-${order.id}`}>Atualizar andamento</label>
        <select id={`status-${order.id}`} value={order.status} disabled={busy} onChange={event => onUpdate(order.id, event.target.value)}>
          {orderStatuses.map(([value, label]) => <option value={value} key={value}>{label}</option>)}
        </select>
        <p className="order-total">{money(order.total)}</p>
      </div>
    </article>
  );
}

function MiniBarChart({ title, data, color = "var(--red)" }) {
  const max = Math.max(1, ...data.map(item => item.value));
  return (
    <section className="chart-card">
      <div className="chart-heading"><div><p className="eyebrow">VISÃO GERAL</p><h2>{title}</h2></div><span className="chart-spark">↗</span></div>
      <div className="bar-chart" role="img" aria-label={`${title}: ${data.map(item => `${item.label}, ${item.value}`).join("; ")}`}>
        {data.map(item => (
          <div className="chart-column" key={item.label}>
            <span className="chart-value">{item.value}</span>
            <div className="chart-bar-track"><span className="chart-bar" style={{ height: `${Math.max(4, item.value / max * 100)}%`, background: color }} /></div>
            <span className="chart-label">{item.label}</span>
          </div>
        ))}
        {data.length === 0 && <p className="board-empty">Os dados aparecerão conforme os pedidos chegarem.</p>}
      </div>
    </section>
  );
}

function ProductEditor({ product, categories, busy, onSave, onCancel }) {
  const [image, setImage] = useState(null);
  const [preview, setPreview] = useState(product?.imagemUrl || "");
  const [error, setError] = useState("");
  useEffect(() => {
    if (!image) return undefined;
    const url = URL.createObjectURL(image);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [image]);
  async function submit(event) {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const data = {
      nome: formData.get("nome"),
      descricao: formData.get("descricao"),
      categoria: formData.get("categoria"),
      preco: Number(formData.get("preco")),
      disponivel: formData.get("disponivel") === "on",
      ordemExibicao: Number(formData.get("ordemExibicao")),
      removerImagem: formData.get("removerImagem") === "on"
    };
    if (!Number.isFinite(data.preco) || data.preco < 0) {
      setError("Informe um preço válido.");
      return;
    }
    onSave(data, image);
  }
  return (
    <section className="editor-card">
      <div className="editor-heading"><div><p className="eyebrow">{product ? "ATUALIZAÇÃO DO CARDÁPIO" : "NOVO ITEM"}</p><h2>{product ? "Editar produto" : "Cadastrar produto"}</h2></div><button className="icon-button" type="button" onClick={onCancel} aria-label="Fechar formulário">×</button></div>
      <form className="admin-form product-editor-form" onSubmit={submit}>
        <label className="photo-upload">
          <span className="photo-preview">{preview ? <img src={preview} alt="Prévia do produto" /> : <span aria-hidden="true">＋</span>}</span>
          <span><b>Foto do produto</b><small>JPEG ou PNG · até 5 MB</small><span className="text-button">Escolher imagem</span></span>
          <input type="file" accept="image/jpeg,image/png" onChange={event => setImage(event.target.files[0] || null)} />
        </label>
        {product?.imagemUrl && <label className="check-row"><input type="checkbox" name="removerImagem" /> Remover foto atual</label>}
        <div className="form-grid">
          <label className="field-wide">Nome do produto<input name="nome" defaultValue={product?.nome || ""} maxLength="120" placeholder="Ex.: Pizza da casa" required /></label>
          <label>Categoria<select name="categoria" defaultValue={product?.categoria || categories[0]?.nome || ""} required>{categories.map(category => <option value={category.nome} key={category.id}>{category.nome}</option>)}</select></label>
          <label>Preço<input name="preco" type="number" min="0" max="99999999.99" step="0.01" defaultValue={product?.preco ?? ""} placeholder="0,00" required /></label>
          <label className="field-wide">Descrição<textarea name="descricao" rows="3" maxLength="500" placeholder="Descreva os ingredientes e o que torna esse item especial." defaultValue={product?.descricao || ""} required /></label>
          <label>Ordem no cardápio<input name="ordemExibicao" type="number" min="0" max="9999" defaultValue={product?.ordemExibicao ?? 0} /></label>
          <label className="check-row"><input name="disponivel" type="checkbox" defaultChecked={product?.disponivel ?? true} /> Disponível para pedidos</label>
        </div>
        {error && <p className="admin-alert">{error}</p>}
        <div className="editor-actions"><button className="admin-secondary-button" type="button" onClick={onCancel}>Cancelar</button><button className="admin-primary-button" disabled={busy || categories.length === 0}>{busy ? "Salvando..." : "Salvar produto"}</button></div>
      </form>
    </section>
  );
}

function CategoryManager({ categories, busy, onSave, onDelete }) {
  const [editing, setEditing] = useState(null);
  async function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await onSave(editing?.id || null, {
      nome: form.get("nome"),
      descricao: form.get("descricao"),
      ordemExibicao: Number(form.get("ordemExibicao")),
      ativa: form.get("ativa") === "on"
      });
      setEditing(null);
    } catch {
      // The parent displays API errors for the whole administration panel.
    }
  }
  return (
    <div className="catalog-layout">
      <section className="editor-card category-form-card">
        <div className="editor-heading"><div><p className="eyebrow">ORGANIZAÇÃO</p><h2>{editing ? "Editar categoria" : "Nova categoria"}</h2></div></div>
        <form className="admin-form" onSubmit={submit}>
          <label>Nome<input name="nome" maxLength="80" defaultValue={editing?.nome || ""} placeholder="Ex.: Pizzas artesanais" required /></label>
          <label>Descrição curta<textarea name="descricao" rows="3" maxLength="250" defaultValue={editing?.descricao || ""} placeholder="Uma frase sobre esta seção do cardápio." /></label>
          <div className="form-grid">
            <label>Ordem<input name="ordemExibicao" type="number" min="0" max="9999" defaultValue={editing?.ordemExibicao ?? 0} /></label>
            <label className="check-row"><input name="ativa" type="checkbox" defaultChecked={editing?.ativa ?? true} /> Ativa no cardápio</label>
          </div>
          <div className="editor-actions">{editing && <button className="admin-secondary-button" type="button" onClick={() => setEditing(null)}>Cancelar edição</button>}<button className="admin-primary-button" disabled={busy}>{editing ? "Salvar alterações" : "Criar categoria"}</button></div>
        </form>
      </section>
      <section className="editor-card">
        <div className="editor-heading"><div><p className="eyebrow">SEÇÕES DO CARDÁPIO</p><h2>{categories.length} categorias</h2></div></div>
        <div className="category-table">
          {categories.map(category => (
            <article className="category-row" key={category.id}>
              <span className="category-order">{String(category.ordemExibicao).padStart(2, "0")}</span>
              <div className="category-summary"><b>{category.nome}</b><small>{category.produtosVinculados} produtos · {category.ativa ? "Visível" : "Oculta"}</small></div>
              <button className="text-button" type="button" onClick={() => setEditing(category)}>Editar</button>
              <button className="icon-button danger" type="button" disabled={busy || category.produtosVinculados > 0} title={category.produtosVinculados ? "Mova ou remova os produtos antes de excluir" : "Excluir categoria"} onClick={() => onDelete(category.id)}>×</button>
            </article>
          ))}
          {categories.length === 0 && <p className="board-empty">Crie sua primeira categoria para organizar o cardápio.</p>}
        </div>
      </section>
    </div>
  );
}

function TableManager({ tables, busy, onSave }) {
  const [editing, setEditing] = useState(null);

  async function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await onSave(editing?.id || null, {
        numero: Number(form.get("numero")),
        nome: form.get("nome"),
        ativa: form.get("ativa") === "on"
      });
      setEditing(null);
    } catch {
      // The parent displays API errors for the whole administration panel.
    }
  }

  return (
    <div className="catalog-layout">
      <section className="editor-card category-form-card">
        <div className="editor-heading"><div><p className="eyebrow">SALÃO</p><h2>{editing ? "Editar mesa" : "Cadastrar mesa"}</h2></div></div>
        <form className="admin-form" key={editing?.id || "new"} onSubmit={submit}>
          <label>Número<input name="numero" type="number" min="1" max="999" defaultValue={editing?.numero ?? ""} required /></label>
          <label>Identificação<input name="nome" maxLength="60" defaultValue={editing?.nome || ""} placeholder="Ex.: Janela 1" required /></label>
          <label className="check-row"><input name="ativa" type="checkbox" defaultChecked={editing?.ativa ?? true} /> Ativa para abrir comandas</label>
          {editing?.comandaAbertaId && <p className="muted-copy">Esta mesa tem uma comanda aberta e não pode ser renumerada ou desativada.</p>}
          <div className="editor-actions">
            {editing && <button className="admin-secondary-button" type="button" onClick={() => setEditing(null)}>Cancelar edição</button>}
            <button className="admin-primary-button" disabled={busy}>{editing ? "Salvar alterações" : "Cadastrar mesa"}</button>
          </div>
        </form>
      </section>
      <section className="editor-card">
        <div className="editor-heading"><div><p className="eyebrow">MESAS CADASTRADAS</p><h2>{tables.length} mesas</h2></div></div>
        <div className="category-table">
          {tables.map(table => (
            <article className="category-row" key={table.id}>
              <span className="category-order">{String(table.numero).padStart(2, "0")}</span>
              <div className="category-summary">
                <b>{table.nome}</b>
                <small>{table.comandaAbertaId ? `Comanda aberta · ${table.codigoComanda}` : table.ativa ? "Livre para atendimento" : "Desativada"}</small>
              </div>
              <span className={`availability-pill ${table.ativa ? "available" : "unavailable"}`}>{table.ativa ? "Ativa" : "Inativa"}</span>
              <button className="text-button" type="button" disabled={busy} onClick={() => setEditing(table)}>Editar</button>
            </article>
          ))}
          {tables.length === 0 && <p className="board-empty">Cadastre a primeira mesa para liberar o atendimento.</p>}
        </div>
      </section>
    </div>
  );
}

function PasswordField({ label, helper, required = false }) {
  const [visible, setVisible] = useState(false);
  const inputId = "team-user-password";

  return (
    <div className="admin-password-field">
      <label htmlFor={inputId}>{label}</label>
      <div className="password-input-wrap">
        <input id={inputId} name="senha" type={visible ? "text" : "password"} minLength="12" maxLength="72" autoComplete="new-password" required={required} />
        <button className="password-visibility" type="button" aria-label={visible ? "Ocultar senha" : "Mostrar senha"} title={visible ? "Ocultar senha" : "Mostrar senha"} onClick={() => setVisible(value => !value)}>
          <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8">
            <path d="M2.5 12s3.4-6 9.5-6 9.5 6 9.5 6-3.4 6-9.5 6-9.5-6-9.5-6Z" />
            <circle cx="12" cy="12" r="2.7" />
          </svg>
        </button>
      </div>
      {helper && <small>{helper}</small>}
    </div>
  );
}

function TeamUserManager({ users, permissions, busy, onSave }) {
  const [editing, setEditing] = useState(null);
  const permissionAreas = permissions.reduce((areas, permission) => {
    if (!areas[permission.area]) areas[permission.area] = [];
    areas[permission.area].push(permission);
    return areas;
  }, {});

  async function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const data = { permissoes: form.getAll("permissoes") };
    if (editing) {
      data.ativo = form.get("ativo") === "on";
      if (form.get("senha")) data.senha = form.get("senha");
    } else {
      data.usuario = form.get("usuario");
      data.senha = form.get("senha");
    }
    try {
      await onSave(editing?.id || null, data);
      setEditing(null);
    } catch {
      // The parent displays API errors for the whole administration panel.
    }
  }

  return (
    <div className="catalog-layout">
      <section className="editor-card category-form-card">
        <div className="editor-heading"><div><p className="eyebrow">ACESSO DA EQUIPE</p><h2>{editing ? `Permissões de ${editing.usuario}` : "Cadastrar usuário"}</h2></div></div>
        <form className="admin-form" key={editing?.id || "new-user"} onSubmit={submit}>
          {!editing && (
            <>
              <label>Usuário<input name="usuario" maxLength="80" autoComplete="off" required /></label>
              <PasswordField label="Senha inicial" required helper="Mínimo de 12 caracteres. O usuário poderá trocar a senha na área interna." />
            </>
          )}
          {editing && (
            <>
              <label className="check-row"><input name="ativo" type="checkbox" defaultChecked={editing.ativo} /> Conta ativa</label>
              <PasswordField label="Redefinir senha" helper="Opcional. Deixe vazio para manter a senha atual; a senha salva nunca pode ser revelada." />
            </>
          )}
          <div className="team-permission-groups">
            {Object.entries(permissionAreas).map(([area, areaPermissions]) => (
              <fieldset className="team-permission-group" key={area}>
                <legend>{area === "SALAO" ? "Salão" : "Cozinha"}</legend>
                {areaPermissions.map(permission => (
                  <label className="check-row" key={permission.codigo}>
                    <input
                      name="permissoes"
                      type="checkbox"
                      value={permission.codigo}
                      defaultChecked={editing?.permissoes.includes(permission.codigo) || false}
                    />
                    {permission.descricao}
                  </label>
                ))}
              </fieldset>
            ))}
          </div>
          <div className="editor-actions">
            {editing && <button className="admin-secondary-button" type="button" onClick={() => setEditing(null)}>Cancelar</button>}
            <button className="admin-primary-button" disabled={busy || permissions.length === 0}>{editing ? "Salvar permissões" : "Criar usuário"}</button>
          </div>
        </form>
      </section>
      <section className="editor-card">
        <div className="editor-heading"><div><p className="eyebrow">CONTAS CADASTRADAS</p><h2>{users.length} usuários</h2></div></div>
        <div className="category-table">
          {users.map(user => (
            <article className="category-row" key={user.id}>
              <div className="category-summary">
                <b>{user.usuario}{user.administradorPrincipal ? " · Principal" : ""}</b>
                <small>{user.administradorPrincipal ? "Acesso total e gerenciamento da equipe" : `${user.permissoes.length} permissões · ${user.ativo ? "Ativo" : "Desativado"}`}</small>
              </div>
              <span className={`availability-pill ${user.ativo ? "available" : "unavailable"}`}>{user.ativo ? "Ativo" : "Inativo"}</span>
              <button className="text-button" type="button" disabled={busy || user.administradorPrincipal} onClick={() => setEditing(user)}>Editar acesso</button>
            </article>
          ))}
          {users.length === 0 && <p className="board-empty">Cadastre o primeiro usuário da equipe.</p>}
        </div>
      </section>
    </div>
  );
}

function PasswordManager({ busy, onSave }) {
  const [message, setMessage] = useState("");
  async function submit(event) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    const currentPassword = form.get("senhaAtual");
    const newPassword = form.get("novaSenha");
    if (newPassword !== form.get("confirmarSenha")) {
      setMessage("A confirmação da nova senha não confere.");
      return;
    }
    if (newPassword.length < 12) {
      setMessage("Use pelo menos 12 caracteres na nova senha.");
      return;
    }
    try {
      await onSave({ senhaAtual: currentPassword, novaSenha: newPassword });
      formElement.reset();
      setMessage("Senha atualizada com segurança.");
    } catch (error) {
      setMessage(error.message);
    }
  }
  return (
    <section className="editor-card password-card">
      <div className="editor-heading"><div><p className="eyebrow">ACESSO E SEGURANÇA</p><h2>Trocar senha</h2><p className="muted-copy">Sua senha é armazenada no banco somente como hash BCrypt.</p></div></div>
      <form className="admin-form" onSubmit={submit}>
        <label>Senha atual<input name="senhaAtual" type="password" autoComplete="current-password" required /></label>
        <label>Nova senha<input name="novaSenha" type="password" autoComplete="new-password" minLength="12" maxLength="72" required /><small>Use 12 caracteres ou mais.</small></label>
        <label>Confirmar nova senha<input name="confirmarSenha" type="password" autoComplete="new-password" minLength="12" maxLength="72" required /></label>
        {message && <p className="admin-alert" role="status">{message}</p>}
        <button className="admin-primary-button" disabled={busy}>Atualizar senha</button>
      </form>
    </section>
  );
}

function PaymentMethodManager({ methods, busy, onSave, onDelete }) {
  const [editing, setEditing] = useState(undefined);
  const [message, setMessage] = useState("");

  async function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await onSave(editing?.id, {
        nome: form.get("nome"),
        ativa: form.get("ativa") === "on",
        ordemExibicao: Number(form.get("ordemExibicao"))
      });
      setEditing(undefined);
      setMessage("");
    } catch (error) {
      setMessage(error.message);
    }
  }

  return (
    <section className="editor-card payment-methods-card">
      <div className="editor-heading"><div><p className="eyebrow">REGISTRO MANUAL</p><h2>Meios aceitos no caixa</h2><p className="muted-copy">Isto só registra o meio informado pela equipe. Nenhuma cobrança ou integração de pagamento é feita pelo sistema.</p></div></div>
      <form className="payment-method-form" key={editing?.id || "new"} onSubmit={submit}>
        <label>Nome<input name="nome" maxLength="80" defaultValue={editing?.nome || ""} placeholder="Ex.: Pix, cartão, ticket" required /></label>
        <label>Ordem<input name="ordemExibicao" type="number" min="0" max="999" defaultValue={editing?.ordemExibicao ?? methods.length + 1} required /></label>
        <label className="payment-method-active"><input name="ativa" type="checkbox" defaultChecked={editing?.ativa ?? true} /> Disponível para fechar comandas</label>
        <div className="payment-method-actions">
          <button className="admin-primary-button" disabled={busy}>{editing ? "Salvar meio" : "Cadastrar meio"}</button>
          {editing && <button className="admin-secondary-button" type="button" onClick={() => setEditing(undefined)}>Cancelar</button>}
        </div>
      </form>
      {message && <p className="admin-alert" role="alert">{message}</p>}
      <div className="payment-method-list">
        {methods.map(method => (
          <article className="category-row" key={method.id}>
            <div className="category-summary"><b>{method.nome}</b><small>Ordem {method.ordemExibicao} · {method.ativa ? "Disponível" : "Desativado"}</small></div>
            <span className={`availability-pill ${method.ativa ? "available" : "unavailable"}`}>{method.ativa ? "Ativo" : "Inativo"}</span>
            <button className="text-button" type="button" disabled={busy} onClick={() => setEditing(method)}>Editar</button>
            <button className="icon-button danger" type="button" disabled={busy} aria-label={`Excluir ${method.nome}`} onClick={() => onDelete(method)}>×</button>
          </article>
        ))}
        {methods.length === 0 && <p className="board-empty">Cadastre ao menos um meio para registrar o fechamento das comandas.</p>}
      </div>
    </section>
  );
}

function BrandManager({ profile, busy, onSave }) {
  const [logo, setLogo] = useState(null);
  const [removeLogo, setRemoveLogo] = useState(false);
  const [preview, setPreview] = useState(profile.logoUrl || "");
  const [error, setError] = useState("");

  useEffect(() => {
    if (!logo) {
      setPreview(removeLogo ? "" : profile.logoUrl || "");
      return undefined;
    }
    const objectUrl = URL.createObjectURL(logo);
    setPreview(objectUrl);
    return () => URL.revokeObjectURL(objectUrl);
  }, [logo, removeLogo, profile.logoUrl]);

  async function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const data = {
      nomeProduto: form.get("nomeProduto"),
      slogan: form.get("slogan"),
      tituloDestaque: form.get("tituloDestaque"),
      textoDestaque: form.get("textoDestaque"),
      tituloSobre: form.get("tituloSobre"),
      textoSobre: form.get("textoSobre")
    };
    if (logo && !["image/jpeg", "image/png"].includes(logo.type)) {
      setError("A logo deve ser uma imagem JPEG ou PNG.");
      return;
    }
    if (logo && logo.size > 5 * 1024 * 1024) {
      setError("A logo deve ter no máximo 5 MB.");
      return;
    }
    setError("");
    const saved = await onSave(data, logo, removeLogo);
    if (saved) {
      setLogo(null);
      setRemoveLogo(false);
    }
  }

  return (
    <section className="editor-card brand-settings-card">
      <div className="editor-heading">
        <div><p className="eyebrow">IDENTIDADE DA LOJA</p><h2>Personalize sua vitrine</h2></div>
      </div>
      <p className="brand-settings-intro">Atualize o nome, a logo e os textos exibidos na loja, no login e nos painéis da equipe. O rodapé institucional permanece fixo.</p>
      <form className="admin-form" onSubmit={submit}>
        <label className="photo-upload brand-logo-upload">
          <span className="photo-preview">{preview ? <img src={preview} alt="Prévia da logo da loja" /> : <span aria-hidden="true">＋</span>}</span>
          <span><b>Logo da loja</b><small>JPEG ou PNG · até 5 MB</small><span className="text-button">Escolher imagem</span></span>
          <input type="file" accept="image/jpeg,image/png" onChange={event => {
            setLogo(event.target.files[0] || null);
            setRemoveLogo(false);
          }} />
        </label>
        {profile.logoUrl && (
          <label className="check-row">
            <input type="checkbox" checked={removeLogo} onChange={event => { setRemoveLogo(event.target.checked); setLogo(null); }} />
            Remover logo atual
          </label>
        )}
        <div className="form-grid">
          <label>Nome do produto<input name="nomeProduto" defaultValue={profile.nomeProduto} maxLength="60" required /></label>
          <label>Slogan curto<input name="slogan" defaultValue={profile.slogan} maxLength="100" required /></label>
          <label className="field-wide">Título principal da loja<input name="tituloDestaque" defaultValue={profile.tituloDestaque} maxLength="120" required /></label>
          <label className="field-wide">Texto de apresentação<textarea name="textoDestaque" defaultValue={profile.textoDestaque} maxLength="350" rows="3" required /></label>
          <label className="field-wide">Título da seção “sobre”<input name="tituloSobre" defaultValue={profile.tituloSobre} maxLength="120" required /></label>
          <label className="field-wide">Texto da seção “sobre”<textarea name="textoSobre" defaultValue={profile.textoSobre} maxLength="350" rows="3" required /></label>
        </div>
        {error && <p className="admin-alert" role="alert">{error}</p>}
        <div className="brand-settings-actions">
          <span>O rodapé, incluindo autoria e acesso da equipe, não é editável por esta área.</span>
          <button className="admin-primary-button" disabled={busy}>{busy ? "Salvando..." : "Salvar identidade"}</button>
        </div>
      </form>
    </section>
  );
}

function Management() {
  const [orders, setOrders] = useState([]);
  const [teamUsers, setTeamUsers] = useState([]);
  const [teamPermissions, setTeamPermissions] = useState([]);
  const [tables, setTables] = useState([]);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [paymentMethods, setPaymentMethods] = useState([]);
  const [siteProfile, setSiteProfile] = useState(defaultSiteProfile);
  const [activeTab, setActiveTab] = useState("overview");
  const [editingProduct, setEditingProduct] = useState(undefined);
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);
  const [search, setSearch] = useState("");
  const [username, setUsername] = useState("");

  async function loadDashboard(silent = false) {
    if (!silent) {
      setBusy(true);
      setMessage("");
    }
    try {
      const [orderData, userData, permissionData, tableData, productData, categoryData, paymentData, account, profile] = await Promise.all([
        adminRequest("/api/admin/orders"),
        adminRequest("/api/admin/users"),
        adminRequest("/api/admin/users/permissions"),
        adminRequest("/api/admin/tables"),
        adminRequest("/api/admin/products"),
        adminRequest("/api/admin/categories"),
        adminRequest("/api/admin/payment-methods"),
        adminRequest("/api/admin/account"),
        adminRequest("/api/admin/site-profile")
      ]);
      setOrders(orderData);
      setTeamUsers(userData);
      setTeamPermissions(permissionData);
      setTables(tableData);
      setProducts(productData);
      setCategories(categoryData);
      setPaymentMethods(paymentData);
      setSiteProfile({ ...defaultSiteProfile, ...profile });
      document.title = `${profile.nomeProduto} — Administração`;
      setUsername(account.usuario);
    } catch (error) {
      setMessage(error.message);
    } finally {
      if (!silent) setBusy(false);
    }
  }

  useEffect(() => {
    loadDashboard();
    const stream = new EventSource("/api/admin/events");
    const refreshOrders = event => {
      let orderEvent;
      try {
        orderEvent = JSON.parse(event.data);
      } catch {
        setMessage("Recebemos uma atualização inválida dos pedidos.");
        return;
      }
      const notice = orderEvent.tipoEntrega !== "SALAO" && orderEvent.eventType === "ORDER_CREATED"
        ? `Novo pedido ${orderEvent.tipoEntrega === "DELIVERY" ? "de delivery" : "para retirada"} #${orderEvent.orderId}.`
        : orderEvent.tipoEntrega !== "SALAO" && orderEvent.status === "PRONTO"
          ? `Pedido #${orderEvent.orderId} pronto para seguir ao cliente.`
          : null;
      void loadDashboard(true).then(() => {
        if (notice) setMessage(notice);
      });
    };
    stream.addEventListener("order", refreshOrders);
    const fallback = window.setInterval(() => loadDashboard(true), 30000);
    return () => {
      stream.removeEventListener("order", refreshOrders);
      stream.close();
      window.clearInterval(fallback);
    };
  }, []);

  async function logout() {
    try {
      const response = await fetch("/logout", { method: "POST", headers: await getCsrfHeaders() });
      if (!response.ok) throw new Error("Não foi possível encerrar a sessão.");
      window.location.assign("/login?logout");
    } catch (error) {
      setMessage(error.message);
    }
  }

  async function updateStatus(id, status) {
    setBusy(true);
    try {
      await adminRequest(`/api/admin/orders/${id}/status`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ status })
      });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
    }
  }

  async function saveTable(id, data) {
    setBusy(true);
    setMessage("");
    try {
      await adminRequest(id ? `/api/admin/tables/${id}` : "/api/admin/tables", {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });
      await loadDashboard();
      setMessage(id ? "Mesa atualizada." : "Mesa cadastrada.");
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
      throw error;
    }
  }

  async function saveTeamUser(id, data) {
    setBusy(true);
    setMessage("");
    try {
      await adminRequest(id ? `/api/admin/users/${id}` : "/api/admin/users", {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });
      await loadDashboard();
      setMessage(id ? "Permissões do usuário atualizadas." : "Usuário da equipe criado.");
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
      throw error;
    }
  }

  async function saveProduct(data, image) {
    setBusy(true);
    setMessage("");
    try {
      const formData = new FormData();
      formData.append("produto", new Blob([JSON.stringify(data)], { type: "application/json" }));
      if (image) formData.append("imagem", image);
      await adminRequest(editingProduct?.id
        ? `/api/admin/products/${editingProduct.id}`
        : "/api/admin/products", {
        method: editingProduct?.id ? "PUT" : "POST",
        body: formData
      });
      setEditingProduct(undefined);
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
    }

    async function saveSiteProfile(data, logo, removeLogo) {
      setBusy(true);
      setMessage("");
      try {
        const formData = new FormData();
        formData.append("perfil", new Blob([JSON.stringify(data)], { type: "application/json" }));
        if (logo) formData.append("logo", logo);
        const endpoint = removeLogo ? "/api/admin/site-profile?removerLogo=true" : "/api/admin/site-profile";
        const updatedProfile = await adminRequest(endpoint, { method: "PUT", body: formData });
        setSiteProfile({ ...defaultSiteProfile, ...updatedProfile });
        document.title = `${updatedProfile.nomeProduto} — Administração`;
        setMessage("Identidade da loja atualizada.");
        return true;
      } catch (error) {
        setMessage(error.message);
        return false;
      } finally {
        setBusy(false);
      }
    }
  }

  async function deleteProduct(product) {
    if (!window.confirm(`Remover “${product.nome}” do cardápio?`)) return;
    setBusy(true);
    try {
      await adminRequest(`/api/admin/products/${product.id}`, { method: "DELETE" });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
    }
  }

  async function saveCategory(id, data) {
    setBusy(true);
    try {
      await adminRequest(id ? `/api/admin/categories/${id}` : "/api/admin/categories", {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
      throw error;
    }
  }

  async function deleteCategory(id) {
    if (!window.confirm("Excluir esta categoria? Esta ação não pode ser desfeita.")) return;
    setBusy(true);
    try {
      await adminRequest(`/api/admin/categories/${id}`, { method: "DELETE" });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
    }
  }

  async function savePaymentMethod(id, data) {
    setBusy(true);
    setMessage("");
    try {
      await adminRequest(id ? `/api/admin/payment-methods/${id}` : "/api/admin/payment-methods", {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
      throw error;
    }
  }

  async function deletePaymentMethod(method) {
    if (!window.confirm(`Excluir “${method.nome}” da lista de meios?`)) return;
    setBusy(true);
    try {
      await adminRequest(`/api/admin/payment-methods/${method.id}`, { method: "DELETE" });
      await loadDashboard();
    } catch (error) {
      setMessage(error.message);
      setBusy(false);
    }
  }

  async function changePassword(data) {
    setBusy(true);
    try {
      await adminRequest("/api/admin/account/password", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });
    } finally {
      setBusy(false);
    }
  }

  const today = new Date();
  const todaysOrders = orders.filter(order => new Date(order.criadoEm).toDateString() === today.toDateString());
  const weekData = Array.from({ length: 7 }, (_, index) => {
    const date = new Date(today);
    date.setDate(today.getDate() - (6 - index));
    const count = orders.filter(order => new Date(order.criadoEm).toDateString() === date.toDateString()).length;
    return { label: date.toLocaleDateString("pt-BR", { weekday: "short" }).replace(".", ""), value: count };
  });
  const statusData = orderStatuses.map(([status, label]) => ({
    label: label.length > 10 ? label.slice(0, 9) + "…" : label,
    value: orders.filter(order => order.status === status).length
  })).filter(item => item.value > 0);
  const todaysSales = todaysOrders.reduce((total, order) => total + Number(order.total), 0);
  const pendingCount = orders.filter(order => ["NOVO", "CONFIRMADO"].includes(order.status)).length;
  const tabLabels = { overview: "Visão geral", brand: "Personalizar loja", orders: "Pedidos", tables: "Mesas", products: "Produtos", categories: "Categorias", payments: "Meios de pagamento", team: "Equipe e permissões", account: "Minha conta" };
  const filteredProducts = products.filter(product =>
    `${product.nome} ${product.categoria}`.toLowerCase().includes(search.toLowerCase()));

  return (
    <div className="admin-app">
      <header className="admin-topbar">
        <Brand management profile={siteProfile} />
        <div className="management-actions">
          <span className="admin-user-pill"><span className="user-avatar">{username.slice(0, 1).toUpperCase() || "A"}</span>{username || "Equipe"}</span>
          <a className="admin-store-link" href={storefrontUrl}>Ver loja <span aria-hidden="true">↗</span></a>
          <a className="admin-store-link" href={internalUrl}>Abrir salão <span aria-hidden="true">↗</span></a>
          <button className="admin-logout" type="button" onClick={logout}>Sair</button>
        </div>
      </header>
      <div className="admin-layout">
        <aside className="admin-sidebar">
          <p className="sidebar-label">PAINEL DA CASA</p>
          <nav aria-label="Navegação da administração">
            {Object.entries(tabLabels).map(([key, label]) => (
              <button className={`sidebar-link${activeTab === key ? " active" : ""}`} type="button" key={key} onClick={() => { setActiveTab(key); setEditingProduct(undefined); }}>
                <span className="sidebar-icon" aria-hidden="true">{({ overview: "◫", orders: "↗", tables: "▤", products: "▦", categories: "☷", payments: "R$", team: "♙", brand: "✦", account: "◉" })[key]}</span>{label}
                {key === "orders" && pendingCount > 0 && <span className="sidebar-count">{pendingCount}</span>}
              </button>
            ))}
          </nav>
          <div className="sidebar-note"><span>✳</span><p>Feito com carinho<br />por <b>Matheus Vieira</b></p></div>
        </aside>
        <main className="admin-content">
          <div className="admin-page-heading">
            <div><p className="eyebrow">{siteProfile.nomeProduto.toUpperCase()} · OPERAÇÃO</p><h1>{tabLabels[activeTab]}<span>.</span></h1><p>{activeTab === "overview" ? "Acompanhe o movimento da sua casa em um só lugar." : ({ orders: "Acompanhe e atualize os pedidos recebidos.", tables: "Cadastre e organize as mesas disponíveis para atendimento.", products: "Gerencie nomes, fotos, preços e disponibilidade.", categories: "Organize as seções que aparecem no cardápio.", payments: "Configure os meios que a equipe poderá registrar no fechamento.", team: "Crie contas e escolha ações permitidas no salão e na cozinha.", brand: "Atualize a identidade visual e os textos da loja sem alterar o rodapé.", account: "Mantenha seu acesso protegido." })[activeTab]}</p></div>
            <div className="admin-heading-actions">
              <button className="admin-secondary-button brand-shortcut" type="button" onClick={() => setActiveTab("brand")}>✦ Personalizar loja</button>
              <button className="admin-secondary-button refresh-admin" type="button" disabled={busy} onClick={loadDashboard}>↻ Atualizar</button>
            </div>
          </div>
          {message && <p className="admin-alert" role="alert">{message}</p>}
          {activeTab === "overview" && (
            <>
              <section className="stat-grid">
                <article className="stat-card"><span className="stat-icon peach">↗</span><small>Pedidos hoje</small><strong>{todaysOrders.length}</strong><span className="stat-note">Pedidos registrados hoje</span></article>
                <article className="stat-card"><span className="stat-icon mint">R$</span><small>Vendas hoje</small><strong>{money(todaysSales)}</strong><span className="stat-note">Soma dos pedidos recebidos</span></article>
                <article className="stat-card"><span className="stat-icon gold">◷</span><small>Aguardando atenção</small><strong>{pendingCount}</strong><span className="stat-note">Novos ou confirmados</span></article>
                <article className="stat-card"><span className="stat-icon lilac">▦</span><small>Itens no cardápio</small><strong>{products.length}</strong><span className="stat-note">{products.filter(product => product.disponivel).length} disponíveis para pedido</span></article>
              </section>
              <section className="chart-grid">
                <MiniBarChart title="Pedidos nos últimos 7 dias" data={weekData} />
                <MiniBarChart title="Pedidos por etapa" data={statusData} color="#75846b" />
              </section>
              <section className="overview-orders">
                <div className="section-title-row"><div><p className="eyebrow">MOVIMENTO RECENTE</p><h2>Últimos pedidos</h2></div><button className="text-button" type="button" onClick={() => setActiveTab("orders")}>Ver todos →</button></div>
                <div className="order-board">{orders.slice(0, 4).map(order => <AdminOrderCard key={order.id} order={order} busy={busy} onUpdate={updateStatus} />)}{orders.length === 0 && <p className="board-empty">Nenhum pedido chegou ainda.</p>}</div>
              </section>
            </>
          )}
          {activeTab === "orders" && <section className="order-board">{orders.map(order => <AdminOrderCard key={order.id} order={order} busy={busy} onUpdate={updateStatus} />)}{orders.length === 0 && <p className="board-empty">Nenhum pedido chegou ainda. Os novos pedidos aparecerão aqui.</p>}</section>}
          {activeTab === "tables" && <TableManager tables={tables} busy={busy} onSave={saveTable} />}
          {activeTab === "team" && <TeamUserManager users={teamUsers} permissions={teamPermissions} busy={busy} onSave={saveTeamUser} />}
          {activeTab === "products" && (
            <>
              {!editingProduct && <div className="product-tools"><label className="search-field"><span aria-hidden="true">⌕</span><input value={search} onChange={event => setSearch(event.target.value)} placeholder="Buscar produto ou categoria" aria-label="Buscar produto ou categoria" /></label><button className="admin-primary-button" type="button" onClick={() => setEditingProduct(null)}>＋ Novo produto</button></div>}
              {editingProduct !== undefined && <ProductEditor product={editingProduct} categories={categories.filter(category => category.ativa)} busy={busy} onSave={saveProduct} onCancel={() => setEditingProduct(undefined)} />}
              {!editingProduct && <section className="editor-card product-list-card"><div className="editor-heading"><div><p className="eyebrow">CARDÁPIO ATUAL</p><h2>{filteredProducts.length} produtos</h2></div></div><div className="product-admin-list">{filteredProducts.map(product => <article className="product-admin-row" key={product.id}><div className="product-admin-image">{product.imagemUrl ? <img src={product.imagemUrl} alt="" /> : <span aria-hidden="true">🍽</span>}</div><div className="product-admin-summary"><b>{product.nome}</b><small>{product.categoria} · {money(product.preco)}</small><span className={`availability-pill ${product.disponivel ? "available" : "unavailable"}`}>{product.disponivel ? "Disponível" : "Pausado"}</span></div><span className="product-order-number">#{String(product.ordemExibicao).padStart(2, "0")}</span><button className="text-button" type="button" onClick={() => setEditingProduct(product)}>Editar</button><button className="icon-button danger" type="button" disabled={busy} aria-label={`Excluir ${product.nome}`} onClick={() => deleteProduct(product)}>×</button></article>)}{filteredProducts.length === 0 && <p className="board-empty">Nenhum produto encontrado.</p>}</div></section>}
            </>
          )}
          {activeTab === "categories" && <CategoryManager categories={categories} busy={busy} onSave={saveCategory} onDelete={deleteCategory} />}
          {activeTab === "payments" && <PaymentMethodManager methods={paymentMethods} busy={busy} onSave={savePaymentMethod} onDelete={deletePaymentMethod} />}
          {activeTab === "brand" && <BrandManager key={JSON.stringify(siteProfile)} profile={siteProfile} busy={busy} onSave={saveSiteProfile} />}
          {activeTab === "account" && <PasswordManager busy={busy} onSave={changePassword} />}
        </main>
      </div>
    </div>
  );
}

function InternalOrderEditor({ products, busy, onSend }) {
  const [selectedProductId, setSelectedProductId] = useState("");
  const [quantity, setQuantity] = useState(1);
  const [items, setItems] = useState([]);
  const [observacoes, setObservacoes] = useState("");
  const productsByCategory = products.reduce((grouped, product) => {
    const category = product.categoria || "Outros";
    if (!grouped.has(category)) grouped.set(category, []);
    grouped.get(category).push(product);
    return grouped;
  }, new Map());

  function addItem(event) {
    event.preventDefault();
    const product = products.find(item => item.id === Number(selectedProductId));
    if (!product) return;
    setItems(current => {
      const existing = current.find(item => item.produtoId === product.id);
      if (existing) {
        return current.map(item => item.produtoId === product.id
          ? { ...item, quantidade: Math.min(20, item.quantidade + Number(quantity)) }
          : item);
      }
      return [...current, { produtoId: product.id, nome: product.nome, preco: product.preco, quantidade: Number(quantity) }];
    });
  }

  async function submit(event) {
    event.preventDefault();
    const sent = await onSend({
      itens: items.map(({ produtoId, quantidade: amount }) => ({ produtoId, quantidade: amount })),
      observacoes
    });
    if (!sent) return;
    setItems([]);
    setObservacoes("");
  }

  return (
    <section className="internal-order-editor">
      <h3>Adicionar pedido à comanda</h3>
      <div className="internal-product-picker">
        <select value={selectedProductId} onChange={event => setSelectedProductId(event.target.value)} aria-label="Produto">
          <option value="">Escolha um produto</option>
          {Array.from(productsByCategory.entries()).map(([category, categoryProducts]) => (
            <optgroup label={category} key={category}>
              {categoryProducts.map(product => <option value={product.id} key={product.id}>{product.nome} · {money(product.preco)}</option>)}
            </optgroup>
          ))}
        </select>
        <input aria-label="Quantidade" type="number" min="1" max="20" value={quantity} onChange={event => setQuantity(Math.max(1, Math.min(20, Number(event.target.value))))} />
        <button className="admin-secondary-button" type="button" disabled={busy || !selectedProductId} onClick={addItem}>Adicionar item</button>
      </div>
      {items.length > 0 && (
        <form onSubmit={submit}>
          <ul className="internal-draft-list">
            {items.map(item => (
              <li key={item.produtoId}>
                <span>{item.quantidade}× {item.nome}</span><b>{money(item.preco * item.quantidade)}</b>
                <button className="text-button" type="button" disabled={busy} onClick={() => setItems(current => current.filter(line => line.produtoId !== item.produtoId))}>Remover</button>
              </li>
            ))}
          </ul>
          <label className="internal-note-field">Observações para cozinha<textarea maxLength="500" value={observacoes} onChange={event => setObservacoes(event.target.value)} placeholder="Sem cebola, ponto da carne..." /></label>
          <button className="admin-primary-button" disabled={busy}>Enviar pedido para a cozinha</button>
        </form>
      )}
      {products.length === 0 && <p className="board-empty">Não há produtos disponíveis no cardápio.</p>}
    </section>
  );
}

function InternalCommandCard({ command, products, methods, busy, canSend, canClose, onSend, onClose }) {
  const [paymentMethodId, setPaymentMethodId] = useState("");
  const readyToClose = command.pedidos.length > 0 && command.pedidos.every(order => order.status === "PRONTO");

  return (
    <article className="internal-command-card">
      <header className="internal-command-heading">
        <div><p className="eyebrow">{command.codigo}</p><h3>{command.mesaNome} · Mesa {command.mesaNumero}</h3><small>Aberta {new Date(command.abertaEm).toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" })}</small></div>
        <strong>{money(command.total)}</strong>
      </header>
      <div className="internal-command-orders">
        {command.pedidos.map(order => (
          <article className="internal-command-order" key={order.id}>
            <div className="internal-order-line"><b>Pedido #{order.id}</b><span className={`internal-status status-${order.status.toLowerCase()}`}>{order.status === "PRONTO" ? "Pronto para servir" : order.status.replaceAll("_", " ")}</span></div>
            <ul>{order.itens.map((item, index) => <li key={`${order.id}-${index}`}>{item.quantidade}× {item.nomeProduto} <span>{money(item.subtotal)}</span></li>)}</ul>
            {order.observacoes && <p className="muted-copy">Cozinha: {order.observacoes}</p>}
          </article>
        ))}
        {command.pedidos.length === 0 && <p className="board-empty">Comanda aberta, ainda sem pedidos.</p>}
      </div>
      {canSend && <InternalOrderEditor products={products} busy={busy} onSend={payload => onSend(command.id, payload)} />}
      {canClose && (
        <div className="internal-checkout">
          <label>Pagamento informado<select value={paymentMethodId} onChange={event => setPaymentMethodId(event.target.value)} disabled={busy}>
            <option value="">Selecionar meio registrado</option>
            {methods.map(method => <option value={method.id} key={method.id}>{method.nome}</option>)}
          </select></label>
          <button className="admin-primary-button" type="button" disabled={busy || !readyToClose || !paymentMethodId} title={!readyToClose ? "Todos os pedidos precisam estar prontos" : "Registrar forma de pagamento e fechar"} onClick={() => onClose(command, Number(paymentMethodId))}>
            Registrar pagamento e fechar comanda
          </button>
          {!readyToClose && <small>Fechamento liberado quando todos os pedidos estiverem prontos.</small>}
        </div>
      )}
    </article>
  );
}

function KitchenTicket({ order, busy, canUpdate, onUpdate, onPrint }) {
  const nextStatus = order.status === "EM_PREPARO" ? "PRONTO" : "EM_PREPARO";
  const nextLabel = nextStatus === "EM_PREPARO" ? "Iniciar preparo" : "Marcar como pronto";
  const orderOrigin = order.tipoEntrega === "SALAO"
    ? `${order.comandaCodigo} · ${order.mesaNome}`
    : order.tipoEntrega === "DELIVERY" ? "Delivery" : "Retirada";
  const orderTitle = order.tipoEntrega === "SALAO"
    ? `Mesa ${order.mesaNumero}`
    : `${order.tipoEntrega === "DELIVERY" ? "Delivery" : "Retirada"} · ${order.cliente}`;
  return (
    <article className="kitchen-ticket" data-order-id={order.id}>
      <header className="kitchen-ticket-heading">
        <div><p className="eyebrow">{orderOrigin}</p><h3>{orderTitle} <span>Pedido #{order.id}</span></h3></div>
        <time>{new Date(order.criadoEm).toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" })}</time>
      </header>
      <ul className="kitchen-items">{order.itens.map((item, index) => <li key={`${order.id}-${index}`}><b>{item.quantidade}×</b> {item.nomeProduto}</li>)}</ul>
      {order.observacoes && <p className="kitchen-note"><b>Observação:</b> {order.observacoes}</p>}
      <div className="internal-ticket-actions no-print">
        <span className={`internal-status status-${order.status.toLowerCase()}`}>{order.status.replaceAll("_", " ")}</span>
        <button className="admin-secondary-button" type="button" onClick={() => onPrint(order.id)}>Imprimir</button>
        {canUpdate && <button className="admin-primary-button" type="button" disabled={busy} onClick={() => onUpdate(order.id, nextStatus)}>{nextLabel}</button>}
      </div>
    </article>
  );
}

function RestaurantOperations() {
  const [activeTab, setActiveTab] = useState(null);
  const [account, setAccount] = useState(null);
  const [tables, setTables] = useState([]);
  const [commands, setCommands] = useState([]);
  const [kitchenOrders, setKitchenOrders] = useState([]);
  const [paymentMethods, setPaymentMethods] = useState([]);
  const [products, setProducts] = useState([]);
  const [siteProfile, setSiteProfile] = useState(defaultSiteProfile);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadOperations(showBusy = true) {
    if (showBusy) setBusy(true);
    try {
      const currentAccount = await adminRequest("/api/internal/account");
      const allowed = new Set(currentAccount.permissoes);
      const isPrincipal = currentAccount.administradorPrincipal;
      const canSalon = isPrincipal || ["SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR"].some(permission => allowed.has(permission));
      const canKitchen = isPrincipal || ["COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR"].some(permission => allowed.has(permission));
      const canSend = isPrincipal || allowed.has("PEDIDO_ENVIAR_COZINHA");
      const canClose = isPrincipal || allowed.has("COMANDA_FECHAR");
      const [tableData, commandData, kitchenData, paymentData, productData] = await Promise.all([
        canSalon ? adminRequest("/api/internal/tables") : Promise.resolve([]),
        canSalon ? adminRequest("/api/internal/commands") : Promise.resolve([]),
        canKitchen ? adminRequest("/api/internal/kitchen/orders") : Promise.resolve([]),
        canClose ? adminRequest("/api/internal/payment-methods") : Promise.resolve([]),
        canSend ? adminRequest("/api/menu") : Promise.resolve([])
      ]);
      setAccount(currentAccount);
      setTables(tableData);
      setCommands(commandData);
      setKitchenOrders(kitchenData);
      setPaymentMethods(paymentData);
      setProducts(productData);
      setError("");
      setActiveTab(current => {
        if (current === "account") return current;
        if (current === "floor" && canSalon) return current;
        if (current === "kitchen" && canKitchen) return current;
        return canSalon ? "floor" : canKitchen ? "kitchen" : "account";
      });
    } catch (cause) {
      setError(cause.message);
    } finally {
      if (showBusy) setBusy(false);
    }
  }

  useEffect(() => {
    loadOperations();
    const timer = window.setInterval(() => loadOperations(false), 12000);
    return () => window.clearInterval(timer);
  }, []);

  useEffect(() => {
    let active = true;
    fetch("/api/site-profile")
      .then(response => {
        if (!response.ok) throw new Error("Não foi possível carregar a identidade do restaurante.");
        return response.json();
      })
      .then(profile => {
        if (active) setSiteProfile({ ...defaultSiteProfile, ...profile });
      })
      .catch(error => console.warn("Falha ao carregar o perfil da loja.", error));
    return () => { active = false; };
  }, []);

  useEffect(() => {
    document.title = `${siteProfile.nomeProduto} — Operação`;
  }, [siteProfile.nomeProduto]);

  const eventPermissions = account?.permissoes?.join("|") || "";
  const canReceiveOrderEvents = account && (
    account.administradorPrincipal
    || account.permissoes.some(permission => [
      "SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR",
      "COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR"
    ].includes(permission))
  );

  useEffect(() => {
    if (!canReceiveOrderEvents) return undefined;
    const stream = new EventSource("/api/internal/events");
    const refreshOrders = event => {
      let orderEvent;
      try {
        orderEvent = JSON.parse(event.data);
      } catch {
        setError("Recebemos uma atualização inválida dos pedidos.");
        return;
      }
      const notice = orderEvent.eventType === "ORDER_CREATED"
        ? `Novo pedido ${orderEvent.tipoEntrega === "SALAO" ? "do salão" : "de delivery/retirada"} #${orderEvent.orderId} recebido na cozinha.`
        : orderEvent.status === "PRONTO"
          ? orderEvent.tipoEntrega === "SALAO"
            ? `Pedido #${orderEvent.orderId} pronto para a Mesa ${orderEvent.mesaNumero}.`
            : `Pedido #${orderEvent.orderId} pronto para delivery/retirada.`
          : null;
      void loadOperations(false).then(() => {
        if (notice) setMessage(notice);
      });
    };
    stream.addEventListener("order", refreshOrders);
    return () => {
      stream.removeEventListener("order", refreshOrders);
      stream.close();
    };
  }, [Boolean(canReceiveOrderEvents), eventPermissions]);

  async function mutate(action, successMessage) {
    setBusy(true);
    setError("");
    setMessage("");
    try {
      await action();
      await loadOperations(false);
      if (successMessage) setMessage(successMessage);
      return true;
    } catch (cause) {
      setError(cause.message);
      return false;
    } finally {
      setBusy(false);
    }
  }

  async function openCommand(table) {
    await mutate(() => adminRequest("/api/internal/commands", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ mesaId: table.id })
    }), `Comanda aberta para ${table.nome}.`);
  }

  async function sendOrder(commandId, payload) {
    return mutate(() => adminRequest(`/api/internal/commands/${commandId}/orders`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    }), "Pedido enviado para a cozinha.");
  }

  async function updateKitchenOrder(orderId, status) {
    await mutate(() => adminRequest(`/api/internal/kitchen/orders/${orderId}/status`, {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ status })
    }), status === "PRONTO" ? "Pedido marcado como pronto." : "Preparo iniciado.");
  }

  async function closeCommand(command, paymentMethodId) {
    const method = paymentMethods.find(item => item.id === paymentMethodId);
    await mutate(() => adminRequest(`/api/internal/commands/${command.id}/close`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ formaPagamentoId: paymentMethodId })
    }), `Comanda ${command.codigo} fechada. Meio registrado: ${method?.nome || "não informado"}. Nenhum pagamento foi processado.`);
  }

  async function changeOwnPassword(data) {
    await adminRequest("/api/internal/account/password", {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data)
    });
  }

  async function logout() {
    try {
      const response = await fetch("/logout", { method: "POST", headers: await getCsrfHeaders() });
      if (!response.ok) throw new Error("Não foi possível encerrar a sessão.");
      window.location.assign("/login?logout");
    } catch (cause) {
      setError(cause.message);
    }
  }

  function printTicket(orderId) {
    const ticket = document.querySelector(`.kitchen-ticket[data-order-id="${orderId}"]`);
    if (!ticket) return;
    ticket.setAttribute("data-print-current", "true");
    document.body.setAttribute("data-printing-ticket", "true");
    try {
      window.print();
    } finally {
      document.body.removeAttribute("data-printing-ticket");
      ticket.removeAttribute("data-print-current");
    }
  }

  const activeCommands = commands;
  const activeTables = tables.filter(table => table.ativa);
  const isPrincipal = account?.administradorPrincipal === true;
  const permissions = new Set(account?.permissoes || []);
  const can = permission => isPrincipal || permissions.has(permission);
  const canSalon = ["SALAO_VISUALIZAR", "COMANDA_ABRIR", "PEDIDO_ENVIAR_COZINHA", "COMANDA_FECHAR"].some(can);
  const canKitchen = ["COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR"].some(can);
  const canSend = can("PEDIDO_ENVIAR_COZINHA");
  const canClose = can("COMANDA_FECHAR");
  const canOpen = can("COMANDA_ABRIR");
  const canUpdateKitchen = can("COZINHA_ATUALIZAR");
  const tabs = {
    ...(canSalon ? { floor: "Salão e comandas" } : {}),
    ...(canKitchen ? { kitchen: "Cozinha" } : {}),
    account: "Minha conta"
  };

  return (
    <div className="internal-app">
      <header className="internal-topbar no-print">
        <Brand management profile={siteProfile} className="internal-brand" href="/operacao.html" />
        <div className="internal-header-actions">
          {isPrincipal && <a className="admin-store-link" href={`${adminUrl}gestao.html`}>Administração ↗</a>}
          <button className="admin-secondary-button" type="button" disabled={busy} onClick={() => loadOperations()}>↻ Atualizar</button>
          <button className="admin-logout" type="button" onClick={logout}>Sair</button>
        </div>
      </header>
      <div className="internal-layout">
        <aside className="internal-sidebar no-print">
          <p className="sidebar-label">CONTROLE DA CASA</p>
          <nav aria-label="Operação interna">
            {Object.entries(tabs).map(([key, label]) => (
              <button className={`sidebar-link${activeTab === key ? " active" : ""}`} type="button" key={key} onClick={() => setActiveTab(key)}>
                <span className="sidebar-icon" aria-hidden="true">{key === "floor" ? "▦" : key === "kitchen" ? "♨" : "◉"}</span>{label}
                {key === "kitchen" && kitchenOrders.length > 0 && <span className="sidebar-count">{kitchenOrders.length}</span>}
              </button>
            ))}
          </nav>
          <div className="sidebar-note"><span>✳</span><p>Pedidos, salão e cozinha<br /><b>sem processar pagamentos</b></p></div>
        </aside>
        <main className="internal-content">
          <div className="admin-page-heading no-print">
            <div><p className="eyebrow">{siteProfile.nomeProduto.toUpperCase()} · EQUIPE</p><h1>{tabs[activeTab] || "Carregando"}<span>.</span></h1><p>{activeTab === "floor" ? "Abra comandas, envie itens à cozinha e registre o fechamento." : activeTab === "kitchen" ? "Fila atualizada automaticamente · clique em imprimir para cada pedido." : "Atualize sua senha de acesso."}</p></div>
          </div>
          {error && <p className="admin-alert no-print" role="alert">{error}</p>}
          {message && <p className="internal-success no-print" role="status">{message}</p>}
          {!account && !error && <p className="board-empty">Carregando permissões da equipe...</p>}
          {account && !canSalon && !canKitchen && activeTab !== "account" && <p className="board-empty">Esta conta não tem permissões de salão ou cozinha. Fale com o administrador da equipe.</p>}
          {activeTab === "floor" && (
            <div className="internal-floor">
              <section className="internal-panel no-print">
                <div className="editor-heading"><div><p className="eyebrow">SALÃO</p><h2>Mesas liberadas</h2></div><span className="internal-count">{activeTables.length} ativas</span></div>
                <div className="internal-table-grid">
                  {activeTables.map(table => (
                    <article className="internal-table-tile" key={table.id}>
                      <div><small>MESA {table.numero}</small><h3>{table.nome}</h3><span>{table.codigoComanda ? `Comanda ${table.codigoComanda}` : "Livre"}</span></div>
                      {table.comandaAbertaId ? <button className="admin-secondary-button" type="button" onClick={() => setActiveTab("floor")}>Em uso · {money(table.totalComanda)}</button>
                        : canOpen ? <button className="admin-primary-button" type="button" disabled={busy} onClick={() => openCommand(table)}>Abrir comanda</button>
                          : <span className="availability-pill available">Livre</span>}
                    </article>
                  ))}
                  {activeTables.length === 0 && <p className="board-empty">Nenhuma mesa ativa cadastrada. Cadastre ou ative mesas em <a href={`${adminUrl}gestao.html`}>Mesas no painel administrativo</a>.</p>}
                </div>
              </section>
              <section className="internal-command-section">
                <div className="editor-heading"><div><p className="eyebrow">ATENDIMENTO ATIVO</p><h2>Comandas abertas</h2></div><span className="internal-count">{activeCommands.length}</span></div>
                <div className="internal-command-grid">
                  {activeCommands.map(command => <InternalCommandCard key={command.id} command={command} products={products} methods={paymentMethods} busy={busy} canSend={canSend} canClose={canClose} onSend={sendOrder} onClose={closeCommand} />)}
                  {activeCommands.length === 0 && <p className="board-empty">Nenhuma comanda aberta. Abra uma comanda em uma mesa livre.</p>}
                </div>
              </section>
            </div>
          )}
          {activeTab === "kitchen" && (
            <section className="internal-kitchen">
              <div className="editor-heading no-print"><div><p className="eyebrow">COMANDAS ENVIADAS</p><h2>Fila da cozinha</h2></div><span className="internal-count">{kitchenOrders.length} pedidos</span></div>
              <div className="kitchen-ticket-grid">
                {kitchenOrders.map(order => <KitchenTicket key={order.id} order={order} busy={busy} canUpdate={canUpdateKitchen} onUpdate={updateKitchenOrder} onPrint={printTicket} />)}
                {kitchenOrders.length === 0 && <p className="board-empty no-print">Aguardando pedidos enviados pelo salão.</p>}
              </div>
            </section>
          )}
          {activeTab === "account" && <PasswordManager busy={busy} onSave={changeOwnPassword} />}
        </main>
      </div>
    </div>
  );
}

if (document.querySelector("#login-root")) {
  createRoot(document.querySelector("#login-root")).render(<AdminLogin />);
} else if (document.querySelector("#management-root")) {
  createRoot(document.querySelector("#management-root")).render(<Management />);
} else if (document.querySelector("#internal-root")) {
  createRoot(document.querySelector("#internal-root")).render(<RestaurantOperations />);
} else {
  createRoot(document.querySelector("#root")).render(<Storefront />);
}
