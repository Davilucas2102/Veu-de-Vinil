// Captura a instancia real criada pelo inicializador do Quarkus (var ui local).
(() => {
  'use strict';
  if (window.ui?.getSystem) return;
  const original = window.SwaggerUIBundle;
  if (typeof original !== 'function') return;
  window.SwaggerUIBundle = new Proxy(original, {
    apply(target, receiver, args) {
      const instance = Reflect.apply(target, receiver, args);
      window.ui = instance;
      return instance;
    }
  });
})();

// Personalizacao local do Swagger UI: selecao dinamica de filtros da vitrine.
(() => {
  'use strict';
  const estados = new WeakMap();
  const tipos = new Set(['COR', 'CANTOR_BANDA', 'GENERO']);

  function parametro(bloco, nome) {
    return [...bloco.querySelectorAll('tr[data-param-name]')]
      .find(tr => tr.getAttribute('data-param-name') === nome &&
                  tr.getAttribute('data-param-in') === 'query');
  }

  // Mantem o campo original conectado ao estado interno do Swagger (React).
  function escrever(input, valor) {
    Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value')
      .set.call(input, valor);
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new Event('change', { bubbles: true }));
  }

  function montar(bloco) {
    const tipo = parametro(bloco, 'tipoFiltro')?.querySelector('select');
    const input = parametro(bloco, 'valor')?.querySelector('input');
    if (!tipo || !input) return;
    const anterior = estados.get(input);
    if (anterior && anterior.painel.isConnected && anterior.tipo === tipo) {
      const ativo = !tipo.disabled && !input.disabled;
      if (ativo !== anterior.ativo) {
        anterior.ativo = ativo;
        anterior.painel.hidden = !ativo;
        anterior.painel.style.display = ativo ? 'flex' : 'none';
        input.hidden = false;
        if (ativo) anterior.carregar();
        else anterior.cancelar();
      }
      if (ativo && !anterior.lista.disabled && anterior.lista.value !== input.value) {
        anterior.lista.value = input.value;
      }
      return;
    }
    if (tipo.disabled || input.disabled) return;
    if (anterior) { anterior.cancelar(); anterior.painel.remove(); }

    const painel = document.createElement('div');
    painel.style.cssText = 'display:flex;flex-wrap:wrap;gap:8px;align-items:center;margin:8px 0';
    const lista = document.createElement('select');
    lista.setAttribute('aria-label', 'Valor do filtro');
    lista.style.maxWidth = '100%';
    const atualizar = document.createElement('button');
    atualizar.type = 'button';
    atualizar.className = 'btn';
    atualizar.textContent = 'Atualizar opções';
    const aviso = document.createElement('small');
    aviso.setAttribute('role', 'status');
    painel.append(lista, atualizar, aviso);
    input.after(painel);
    let versao = 0;

    function mensagem(texto) {
      lista.replaceChildren(new Option(texto, ''));
      lista.disabled = true;
    }

    async function carregar(limpar = false) {
      const pedido = ++versao;
      const categoria = tipo.value;
      if (limpar) escrever(input, '');
      // Campo original continua acessivel caso a API de opcoes falhe.
      input.hidden = false;
      mensagem('Carregando...');
      aviso.textContent = '';
      if (!tipos.has(categoria)) {
        mensagem('Selecione o tipo de filtro');
        return;
      }
      try {
        const resposta = await fetch('/ecommerce/vinis/filtros?tipoFiltro=' +
          encodeURIComponent(categoria), {
          headers: { Accept: 'application/json' }, cache: 'no-store'
        });
        if (!resposta.ok) throw new Error('HTTP ' + resposta.status);
        const dados = await resposta.json();
        if (pedido !== versao || !input.isConnected || tipo.value !== categoria) return;
        if (!Array.isArray(dados) || dados.some(v => typeof v !== 'string')) {
          throw new Error('Resposta inesperada');
        }
        const valores = [...new Set(dados.filter(v => v.trim()))];
        lista.replaceChildren(new Option('Selecione uma opção', ''));
        for (const valor of valores) lista.add(new Option(valor, valor));
        if (!valores.length) {
          mensagem('Nenhuma opção disponível');
          aviso.textContent = 'Cadastre vinis disponíveis e atualize as opções.';
          return;
        }
        lista.disabled = false;
        if (valores.includes(input.value)) lista.value = input.value;
        else escrever(input, '');
        input.hidden = true;
      } catch (erro) {
        if (pedido !== versao || !input.isConnected) return;
        mensagem('Não foi possível carregar');
        aviso.textContent = 'Tente atualizar ou use o campo de texto original.';
      }
    }

    estados.set(input, { painel, tipo, lista, ativo: true, carregar, cancelar: () => ++versao });
    lista.addEventListener('change', () => escrever(input, lista.value));
    atualizar.addEventListener('click', () => carregar());
    tipo.addEventListener('change', () => carregar(true));
    carregar();
  }

  function verificar() {
    for (const bloco of document.querySelectorAll('.opblock')) {
      const caminho = bloco.querySelector('.opblock-summary-path');
      if (caminho && (caminho.getAttribute('data-path') || caminho.textContent.trim())
          === '/ecommerce/vinis/filtrar') montar(bloco);
    }
  }

  function iniciar() {
    let pendente = false;
    const observer = new MutationObserver(() => {
      if (pendente) return;
      pendente = true;
      requestAnimationFrame(() => { pendente = false; verificar(); });
    });
    observer.observe(document.body, { childList: true, subtree: true, attributes: true,
      attributeFilter: ['disabled', 'value'] });
    verificar();
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', iniciar);
  else iniciar();
})();

// Seletores adicionais do Veu de Vinil. Nao modifica regras do servidor.
(() => {
  'use strict';
  const montados = new Map();
  const ufs = new Set(['AC','AL','AP','AM','BA','CE','DF','ES','GO','MA','MT','MS','MG','PA','PB','PR','PE','PI','RJ','RN','RS','RO','RR','SC','SP','SE','TO']);
  const idValido = n => Number.isSafeInteger(n) && n > 0;
  const objeto = v => v !== null && typeof v === 'object' && !Array.isArray(v);
  const el = (tag, text) => { const e = document.createElement(tag); if (text) e.textContent = text; return e; };
  function escrever(campo, valor) {
    const proto = campo instanceof HTMLTextAreaElement ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype;
    Object.getOwnPropertyDescriptor(proto, 'value').set.call(campo, valor);
    campo.dispatchEvent(new Event('input', {bubbles:true}));
    campo.dispatchEvent(new Event('change', {bubbles:true}));
  }
  function ler(campo) {
    try { const d = JSON.parse(campo.value); return objeto(d) ? d : null; } catch { return null; }
  }
  function jwt() {
    try {
      const ui = window.ui;
      const sistema = ui?.getSystem?.() || ui;
      const auth = sistema?.authSelectors?.authorized?.();
      const valor = auth?.getIn?.(['bearerAuth','value']) ?? auth?.toJS?.()?.bearerAuth?.value ?? auth?.bearerAuth?.value;
      // Nunca usa armazenamento, token de refresh, ou credenciais de outra origem.
      return typeof valor === 'string' ? valor.replace(/^Bearer\s+/i, '').trim() : '';
    } catch { return ''; }
  }
  async function dados(path, token, signal) {
    const headers = {Accept:'application/json'};
    if (token) headers.Authorization = 'Bearer ' + token;
    const resposta = await fetch(path, {headers, signal, cache:'no-store', credentials:'same-origin', redirect:'error'});
    if (!resposta.ok) throw new Error('HTTP ' + resposta.status);
    const json = await resposta.json();
    if (!Array.isArray(json)) throw new Error('Resposta inesperada');
    return json;
  }
  function opcoes(lista, valores, texto, atual) {
    lista.replaceChildren(new Option(texto, ''));
    for (const v of valores) lista.add(new Option(v.label, String(v.id)));
    lista.value = String(atual ?? '');
    if (!lista.value) lista.value = '';
    lista.disabled = valores.length === 0;
  }
  function seletor(pai, titulo, multi=false) {
    const label = el('label', titulo); label.style.cssText = 'display:block;margin:8px 0 3px;font-weight:600';
    const s = el('select'); s.setAttribute('aria-label', titulo); s.style.cssText = 'max-width:100%;width:100%;margin:0 0 5px';
    if (multi) { s.multiple=true; s.size=5; }
    label.append(s); pai.append(label); return s;
  }
  function botao(pai, titulo, acao) {
    const b=el('button',titulo); b.type='button'; b.className='btn'; b.style.margin='4px 6px 4px 0'; b.addEventListener('click',acao); pai.append(b); return b;
  }
  function painel(campo, titulo) {
    const p=el('div'); p.className='veudevinil-seletores';
    p.style.cssText='border:1px solid #778899;border-radius:5px;padding:12px;margin:8px 0;color:inherit';
    p.append(el('strong',titulo));
    const aviso=el('p'); aviso.setAttribute('role','status'); aviso.style.margin='8px 0';
    campo.before(p); p.append(aviso); return {p,aviso};
  }
  const linha = (bloco,nome,onde) => [...bloco.querySelectorAll('tr[data-param-name]')].find(tr=>tr.dataset.paramName===nome && tr.dataset.paramIn===onde);
  function campoBody(bloco) { return bloco.querySelector('textarea.body-param__text, .opblock-section-request-body textarea, .body-param textarea'); }
  function mutar(ctx, fn) {
    if (ctx.campo.disabled || ctx.campo.readOnly || !ctx.campo.isConnected) return false;
    if (ctx.protegido && (!ctx.token || jwt() !== ctx.token)) { ctx.reset(); return false; }
    const d=ler(ctx.campo);
    if (!d) { ctx.aviso.textContent='Corrija o JSON antes de usar os seletores.'; return false; }
    if (fn(d)===false) { ctx.aviso.textContent='Confira a estrutura do JSON e tente novamente.'; return false; }
    escrever(ctx.campo, JSON.stringify(d,null,2));
    ctx.aviso.textContent='JSON atualizado. Confira os demais campos e clique em Execute.';
    return true;
  }
  function contexto(campo,titulo,protegido=false) {
    const {p,aviso}=painel(campo,titulo);
    const area=el('div'); p.append(area);
    const ctx={campo,p,aviso,area,protegido,token:'',controller:null,seq:0,reset(){
      this.seq++; this.controller?.abort(); this.controller=null; this.token=''; this.area.replaceChildren();
      this.aviso.textContent=this.protegido?'Autorize com o token adequado e clique em Carregar opções.':'Clique em Carregar opções.';
    }};
    ctx.reset(); montados.set(campo,ctx); return ctx;
  }
  function carregador(ctx, tarefa) {
    botao(ctx.p,'Carregar / atualizar opções',async()=>{
      ctx.reset(); const token=ctx.protegido?jwt():'';
      if(ctx.protegido&&!token){ctx.aviso.textContent='Faça login e use Authorize (bearerAuth) com o accessToken. Depois carregue as opções.';return;}
      ctx.token=token; const seq=ctx.seq; const ctrl=new AbortController(); ctx.controller=ctrl;
      const valido=()=>ctx.seq===seq&&ctx.campo.isConnected&&!ctx.campo.disabled&&!ctx.campo.readOnly&&(!ctx.protegido||jwt()===token);
      ctx.aviso.textContent='Carregando opções...';
      try { const resultado=await tarefa(token,ctrl.signal); if(!valido())return; resultado(); ctx.aviso.textContent='Selecione as opções desejadas. Nenhum cadastro será executado automaticamente.'; }
      catch(e){ if(!valido())return; ctx.area.replaceChildren(); ctx.aviso.textContent='Não foi possível carregar: '+(e.message?.startsWith('HTTP ')?e.message:'verifique a conexão')+'. Confira a autorização ou use os campos originais.'; }
    });
  }
  const gruposValidos = gs => gs.filter(g=>idValido(g.idVinilBase)&&Array.isArray(g.versoes));
  const versoesValidas = g => (g?.versoes||[]).filter(v=>idValido(v.id));
  function edicoes(pai, grupos, atual, aplicar, apenasDisponiveis) {
    const album=seletor(pai,'Álbum'); const versao=seletor(pai,'Versão do vinil');
    const gAtual=grupos.find(g=>versoesValidas(g).some(v=>v.id===atual));
    opcoes(album,grupos.map(g=>({id:g.idVinilBase,label:g.titulo})), 'Selecione o álbum',gAtual?.idVinilBase);
    function preencher(id) {
      const g=grupos.find(g=>String(g.idVinilBase)===album.value);
      const vs=versoesValidas(g);
      opcoes(versao,vs.map(v=>({id:v.id,label:`${v.titulo} — ${v.tipoEdicao||'Original'}${v.selecionavel?'':' (indisponível)'}`})), 'Selecione a versão',id);
      if(apenasDisponiveis) for(const o of versao.options) if(o.value&&!vs.find(v=>String(v.id)===o.value)?.selecionavel)o.disabled=true;
      if(versao.selectedOptions[0]?.disabled)versao.value='';
    }
    preencher(atual);
    album.addEventListener('change',()=>{preencher(null); aplicar(null);});
    versao.addEventListener('change',()=>{if(versao.value&&!versao.selectedOptions[0]?.disabled)aplicar(Number(versao.value));});
    return {album,versao};
  }
  function catalogo(campo, caminho) {
    const ctx=contexto(campo,'Selecionar álbum e versão');
    carregador(ctx,async(_,signal)=>{
      const gs=gruposValidos(await dados('/ecommerce/vinis/grupos','',signal));
      return ()=>edicoes(ctx.area,gs,Number(campo.value),id=>escrever(campo,id===null?'':String(id)),caminho==='/ecommerce/vinis/{id}');
    });
  }
  function uf(campo,bloco) {
    // O enum do backend fornece o dropdown real de query. Sincroniza o JSON
    // somente quando o usuario escolhe a UF ou solicita a aplicacao.
    const native=linha(bloco,'estado','query')?.querySelector('select');
    if(!native)return;
    const ctx=contexto(campo,'Estado do endereço');
    ctx.aviso.textContent='Use o dropdown estado, acima, e aplique ao corpo JSON para evitar divergências.';
    const aplicar=()=>{if(!ufs.has(native.value)) {ctx.aviso.textContent='Selecione uma UF no parâmetro estado.';return;}
      mutar(ctx,d=>{if(!objeto(d.endereco))return false; d.endereco.estado=native.value;});};
    botao(ctx.p,'Aplicar UF ao JSON',aplicar);
    native.addEventListener('change',aplicar); ctx.limpar=()=>native.removeEventListener('change',aplicar);
  }
  function administrativo(campo,especial) {
    const ctx=contexto(campo,'Selecionar artistas, gênero e relacionamentos',true);
    carregador(ctx,async(token,signal)=>{
      const [artistas,generos,bases]=await Promise.all([dados('/cantores',token,signal),dados('/estilos-musicais',token,signal),especial?dados('/vinis/originais',token,signal):Promise.resolve([])]);
      return ()=>{
        const d=ler(campo)||{};
        const a=seletor(ctx.area,'Cantores / bandas (Ctrl para selecionar vários)',true);
        for(const v of artistas.filter(v=>idValido(v.id))) {const o=new Option(v.nome,String(v.id));o.selected=Array.isArray(d.idsCantores)&&d.idsCantores.includes(v.id);a.add(o);}
        a.disabled=!a.options.length;
        botao(ctx.area,'Aplicar artistas ao JSON',()=>mutar(ctx,j=>{j.idsCantores=[...a.selectedOptions].map(o=>Number(o.value));}));
        const g=seletor(ctx.area,'Gênero musical');opcoes(g,generos.filter(v=>idValido(v.id)).map(v=>({id:v.id,label:v.nome})), 'Selecione o gênero',d.idEstiloMusical);
        g.addEventListener('change',()=>{if(g.value)mutar(ctx,j=>{j.idEstiloMusical=Number(g.value);});});
        if(especial){const b=seletor(ctx.area,'Álbum original');opcoes(b,bases.filter(v=>idValido(v.id)).map(v=>({id:v.id,label:v.titulo})), 'Selecione o original',d.idVinilBase);b.addEventListener('change',()=>{if(b.value)mutar(ctx,j=>{j.idVinilBase=Number(b.value);});});}
      };
    });
  }
  function pedido(campo) {
    const ctx=contexto(campo,'Endereço de entrega e itens do pedido',true);
    carregador(ctx,async(token,signal)=>{
      const [enderecos,grupos]=await Promise.all([dados('/cliente/enderecos',token,signal),dados('/ecommerce/vinis/grupos','',signal)]);
      const gs=gruposValidos(grupos);
      return ()=>{
        const e=seletor(ctx.area,'Endereço de entrega');
        const end=enderecos.filter(v=>idValido(v.id)).map(v=>({id:v.id,label:[v.logradouro,v.numero,v.bairro,v.cidade,v.estado,v.cep].filter(Boolean).join(' — ')}));
        opcoes(e,end,end.length?'Selecione o endereço':'Nenhum endereço cadastrado',ler(campo)?.idEnderecoEntrega);
        e.addEventListener('change',()=>{if(e.value)mutar(ctx,j=>{j.idEnderecoEntrega=Number(e.value);});});
        const itens=el('div');ctx.area.append(itens);
        function render(){
          itens.replaceChildren(); const d=ler(campo); if(!d||!Array.isArray(d.itens)){itens.append(el('p','O JSON precisa ter um array itens.'));return;}
          d.itens.forEach((item,i)=>{
            const linha=el('div');linha.style.cssText='border-top:1px solid #778899;margin-top:8px;padding-top:8px';itens.append(linha);linha.append(el('strong','Item '+(i+1)));
            edicoes(linha,gs,item?.idVinil,id=>mutar(ctx,j=>{if(!Array.isArray(j.itens)||!objeto(j.itens[i]))return false;j.itens[i].idVinil=id;}),true);
          });
        }
        botao(ctx.area,'Adicionar item ao JSON',()=>{if(mutar(ctx,j=>{if(!Array.isArray(j.itens))return false;j.itens.push({idVinil:null,quantidade:1});}))render();});
        botao(ctx.area,'Atualizar seletores dos itens',render);render();
        ctx.area.append(el('p','Informe quantidade, forma de pagamento e valorTotal no JSON. O servidor continua validando o preço e o estoque.'));
      };
    });
  }
  function verificar(){
    for(const [campo,ctx] of montados){
      if(!campo.isConnected||campo.disabled||campo.readOnly||!ctx.p.isConnected){ctx.reset();ctx.limpar?.();ctx.p.remove();montados.delete(campo);}
      else if(ctx.protegido&&ctx.token&&ctx.token!==jwt())ctx.reset();
    }
    for(const bloco of document.querySelectorAll('.opblock')){
      const cp=bloco.querySelector('.opblock-summary-path');if(!cp)continue;
      const path=cp.getAttribute('data-path')||cp.textContent.trim();
      const metodo=bloco.querySelector('.opblock-summary-method')?.textContent.trim();
      let campo, montar;
      if(metodo==='GET'&&['/ecommerce/vinis/{id}','/ecommerce/vinis/{id}/versoes'].includes(path)){
        campo=linha(bloco,'id','path')?.querySelector('input');montar=()=>catalogo(campo,path);
      }else if((metodo==='POST'&&path==='/ecommerce/cadastro/completo')||(metodo==='PUT'&&path==='/ecommerce/cadastro/complementar')){
        campo=campoBody(bloco);montar=()=>uf(campo,bloco);
      }else if(metodo==='POST'&&path==='/pedidos'){
        campo=campoBody(bloco);montar=()=>pedido(campo);
      }else if((metodo==='POST'&&['/vinis','/vinis/versoes-especiais'].includes(path))||(metodo==='PUT'&&['/vinis/{id}','/vinis/versoes-especiais/{id}'].includes(path))){
        campo=campoBody(bloco);montar=()=>administrativo(campo,path.includes('versoes-especiais'));
      }
      if(campo&&!campo.disabled&&!campo.readOnly&&!montados.has(campo)&&bloco.querySelector('.try-out__btn.cancel'))montar();
    }
  }
  function iniciar(){let agendado=false;const agenda=()=>{if(!agendado){agendado=true;requestAnimationFrame(()=>{agendado=false;verificar();});}};
    new MutationObserver(agenda).observe(document.body,{childList:true,subtree:true,attributes:true,attributeFilter:['disabled','readonly','class']});
    // Limpa opções privadas quando a autorização é removida/trocada, inclusive sem mutação do DOM.
    setInterval(agenda,700);verificar();}
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',iniciar);else iniciar();
})();

// VEUVINIL_SWAGGER_V5 — Login modal para o Swagger UI. Usa os endpoints REST existentes.
(() => {
  'use strict';
  const chave = 'bearerAuth';
  const rotas = Object.freeze({ADMIN:'/auth/login/admin', CLIENTE:'/auth/login/cliente'});
  const criar = (tag, texto) => { const e = document.createElement(tag); if (texto) e.textContent = texto; return e; };
  const sistema = () => window.ui?.getSystem?.() || window.ui;
  function tokenAtual() {
    const a = sistema()?.authSelectors?.authorized?.();
    return a?.getIn?.([chave,'value']) ?? a?.toJS?.()?.[chave]?.value ?? a?.[chave]?.value ?? '';
  }
  function desautorizar() {
    const s = sistema();
    if (typeof s?.authActions?.logout !== 'function') throw new Error('Swagger indisponível');
    s.authActions.logout([chave]);
    if (tokenAtual()) throw new Error('Não foi possível limpar a autorização');
  }
  let sessao = null, pedido = null, dialogo, barra, estado, sair, botoes = [], erro, form, email, senha, entrar, titulo, perfil;
  function atualizar() {
    let token = '';
    try { token = tokenAtual(); } catch { return; }
    if (sessao && token !== sessao.token) sessao = null;
    if (sessao && Date.now() >= sessao.expira) {
      try { desautorizar(); } catch { /* o servidor continua validando a validade do JWT */ }
      sessao = null; token = tokenAtual();
    }
    if (!estado || !barra?.isConnected) return;
    const texto = pedido ? 'Autenticando…' : sessao ? 'Autenticado: '+sessao.perfil : token ? 'Autorizado pelo Swagger' : 'Não autenticado';
    if (estado.textContent !== texto) estado.textContent = texto;
    sair.disabled = !token && !pedido;
    for (const b of botoes) b.disabled = !!pedido;
  }
  function fechar() {
    pedido?.abort(); pedido = null;
    form?.reset(); if (erro) erro.textContent = '';
    if (entrar) entrar.disabled = false;
    if (dialogo?.open) dialogo.close();
    atualizar();
  }
  function botao(texto, acao, classe='') {
    const b=criar('button',texto); b.type='button'; b.className='vd-login-btn '+classe;
    b.addEventListener('click',acao); return b;
  }
  function abrir(p) {
    if (pedido || !Object.hasOwn(rotas,p)) return;
    perfil=p; form.reset(); erro.textContent='';
    titulo.textContent=p==='ADMIN'?'Login administrativo':'Login do cliente';
    dialogo.showModal(); email.focus();
  }
  async function autenticar(ev) {
    ev.preventDefault(); if (pedido || !form.reportValidity()) return;
    const rota=rotas[perfil], esperado=perfil;
    const payload=JSON.stringify({email:email.value.trim(),senha:senha.value});
    senha.value=''; erro.textContent=''; entrar.disabled=true;
    const ctrl=new AbortController(); pedido=ctrl; sessao=null;
    const timeout=setTimeout(()=>ctrl.abort(),20000);
    atualizar();
    try {
      // Ao trocar de conta, não mantém permissões da conta anterior.
      if (!sistema()?.authActions?.logout) { erro.textContent='Swagger ainda não disponibilizou a autorização. Atualize a página (Ctrl+F5).'; return; }
      desautorizar();
      const r=await fetch(rota,{method:'POST',headers:{'Content-Type':'application/json',Accept:'application/json'},body:payload,cache:'no-store',credentials:'same-origin',redirect:'error',signal:ctrl.signal});
      if (pedido!==ctrl) return;
      if (!r.ok) {
        erro.textContent=r.status===401?'E-mail ou senha inválidos.':r.status===403?'Esta conta não tem acesso a este tipo de login.':'Não foi possível autenticar (HTTP '+r.status+').';
        return;
      }
      const d=await r.json(); if(pedido!==ctrl)return;
      const t=d?.accessToken;
      if (typeof t!=='string'||!t.trim()||d?.usuario?.perfil!==esperado) { erro.textContent='Resposta de autenticação incompatível com o perfil solicitado.'; return; }
      const ui=window.ui;
      if (typeof ui?.preauthorizeApiKey!=='function') throw new Error('Swagger não disponível');
      // API pública do Swagger: recebe somente o token, sem prefixo Bearer.
      ui.preauthorizeApiKey(chave,t);
      if (tokenAtual()!==t) { desautorizar(); throw new Error('Swagger não autorizou'); }
      const segundos=Number(d.expiresIn);
      sessao={token:t,perfil:esperado,expira:Date.now()+(Number.isFinite(segundos)&&segundos>0?segundos*1000:300000)};
      fechar();
    } catch {
      if (pedido===ctrl) { try { desautorizar(); } catch {} erro.textContent=ctrl.signal.aborted?'Tempo de resposta excedido. Tente novamente.':'Não foi possível concluir o login. Verifique a API e o Swagger.'; }
    } finally {
      clearTimeout(timeout);
      if(pedido===ctrl){pedido=null;entrar.disabled=false;atualizar();}
    }
  }
  function montarDialogo() {
    const css=criar('style'); css.textContent=`
      .vd-login-bar{display:flex;flex-wrap:wrap;gap:8px;align-items:center;position:fixed;right:16px;bottom:16px;z-index:10000;max-width:calc(100vw - 32px);box-sizing:border-box;margin:0;padding:12px;border:1px solid #8292a4;border-radius:6px;background:#16212c;color:#f1f5f9;font:14px system-ui,sans-serif}
      .vd-login-bar .vd-login-status{margin-left:auto;color:#d4e4f3;font-size:13px}
      .vd-login-btn{background:#293b4e;color:#fff;border:1px solid #8ba3ba;border-radius:4px;padding:8px 13px;font:600 13px system-ui,sans-serif;cursor:pointer}
      .vd-login-btn:hover{background:#39536d}.vd-login-btn:disabled{opacity:.55;cursor:default}.vd-login-btn.vd-primary{background:#176b4c;border-color:#5bba91}
      #vd-login-dialog{box-sizing:border-box;width:min(440px,calc(100vw - 32px));border:1px solid #8292a4;border-radius:9px;padding:24px;background:#18232e;color:#f1f5f9;font:14px system-ui,sans-serif;box-shadow:0 16px 60px #0008}
      #vd-login-dialog::backdrop{background:#000a} #vd-login-dialog h2{margin:0 0 18px;font-size:21px;color:inherit} #vd-login-dialog label{display:block;margin:12px 0 5px;font-weight:600;color:inherit}
      #vd-login-dialog input{box-sizing:border-box;width:100%;padding:10px;border-radius:4px;background:#101923;color:#fff;border:1px solid #8292a4;font:inherit}
      #vd-login-dialog .vd-login-error{color:#ffb4b4;min-height:20px;margin:12px 0} #vd-login-dialog .vd-login-actions{display:flex;gap:8px;justify-content:flex-end}
      .veudevinil-seletores p,.veudevinil-seletores label{color:inherit!important;opacity:1!important}
    `; document.head.append(css);
    dialogo=criar('dialog');dialogo.id='vd-login-dialog';dialogo.setAttribute('aria-labelledby','vd-login-title');
    titulo=criar('h2');titulo.id='vd-login-title';
    form=criar('form');form.append(titulo);
    const le=criar('label','E-mail');le.htmlFor='vd-login-email';email=criar('input');email.id=le.htmlFor;email.type='email';email.required=true;email.autocomplete='username';
    const ls=criar('label','Senha');ls.htmlFor='vd-login-password';senha=criar('input');senha.id=ls.htmlFor;senha.type='password';senha.required=true;senha.autocomplete='current-password';
    erro=criar('div');erro.className='vd-login-error';erro.setAttribute('role','alert');
    const a=criar('div');a.className='vd-login-actions';entrar=criar('button','Entrar');entrar.className='vd-login-btn vd-primary';entrar.type='submit';
    a.append(botao('Cancelar',fechar),entrar);form.append(le,email,ls,senha,erro,a);dialogo.append(form);document.body.append(dialogo);
    form.addEventListener('submit',autenticar);dialogo.addEventListener('cancel',ev=>{ev.preventDefault();fechar();});
  }
  function montar() {
    if (!dialogo) montarDialogo();
    if (barra?.isConnected) return;
    if (!document.body) return;
    barra=criar('div');barra.className='vd-login-bar';barra.id='vd-login-bar';
    botoes=[botao('Login administrativo',()=>abrir('ADMIN'),'vd-primary'),botao('Login do cliente',()=>abrir('CLIENTE'))];
    sair=botao('Sair',()=>{fechar();try{desautorizar();sessao=null;atualizar();}catch{estado.textContent='Use Authorize → Logout para sair.';}});
    estado=criar('span');estado.className='vd-login-status';estado.setAttribute('role','status');
    barra.append(...botoes,sair,estado);
    const marca=criar('small','v5');marca.style.color='#b9cddd';barra.append(marca);
    // Fora da árvore React do Swagger, para não alterar a renderização dos endpoints.
    document.body.append(barra); atualizar();
  }
  function iniciar(){montar();setInterval(()=>{montar();atualizar();},500);}
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',iniciar);else iniciar();
})();
