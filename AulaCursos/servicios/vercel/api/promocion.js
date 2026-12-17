const endpoint = 'https://firestore.googleapis.com/v1/projects/aulacursos-30274/databases/(default)/documents/portada';
const inicial = { codigo: 'EXCEL-BASICO', mensaje: 'Selección de la semana' };

export default async function handler(req, res) {
    res.setHeader('Cache-Control', 'no-store');
    try {
        if (req.method === 'GET') {
            const lista = [];
            let pagina = '';
            do {
                const url = new URL(endpoint);
                url.searchParams.set('pageSize', '100');
                if (pagina) url.searchParams.set('pageToken', pagina);
                const r = await fetch(url);
                if ([403,404].includes(r.status)) break;
                if (!r.ok) return res.status(502).json({mensaje:'No se pudo consultar la selección.'});
                const datos = await r.json();
                for (const doc of datos.documents || []) {
                    lista.push({codigo:doc.fields.codigo.stringValue, mensaje:doc.fields.mensaje.stringValue, fecha:doc.updateTime});
                }
                pagina = datos.nextPageToken || '';
            } while (pagina);
            lista.sort((a,b)=>b.fecha.localeCompare(a.fecha));
            if (!lista.length) lista.push(inicial);
            return res.status(200).json(req.query?.lista === '1' ? lista : lista[0]);
        }
        if (req.method !== 'POST') {
            res.setHeader('Allow', 'GET, POST');
            return res.status(405).json({mensaje: 'Método no admitido.'});
        }
        const auth = req.headers.authorization || '';
        if (!auth.startsWith('Bearer ')) return res.status(401).json({mensaje:'Se requiere una cuenta autorizada.'});
        const {codigo,mensaje} = req.body || {};
        if (typeof codigo !== 'string' || !/^[A-Za-z0-9_-]{1,80}$/.test(codigo) ||
            typeof mensaje !== 'string' || !mensaje.trim() || mensaje.length > 120)
            return res.status(400).json({mensaje:'Revisa la selección.'});
        const r = await fetch(endpoint+'/'+encodeURIComponent(codigo), {method:'PATCH',headers:{Authorization:auth,'Content-Type':'application/json'},
            body:JSON.stringify({fields:{codigo:{stringValue:codigo},mensaje:{stringValue:mensaje}}})});
        if (!r.ok) return res.status([401,403].includes(r.status)?r.status:502).json({mensaje:'No se pudo publicar la selección.'});
        return res.status(201).json({codigo,mensaje});
    } catch {
        return res.status(502).json({mensaje:'Servicio temporalmente no disponible.'});
    }
}
