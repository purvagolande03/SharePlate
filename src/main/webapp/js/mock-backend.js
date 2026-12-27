/**
 * SharePlate Mock Backend — localStorage Fallback
 * ================================================
 * ⚠️ DEMO MODE: This file intercepts all /shareplate/api/* fetch calls and
 * serves data from localStorage. In production, remove this script and
 * deploy the Java WAR to Tomcat with a real MySQL database.
 *
 * This exists solely because Java/Maven/MySQL are not installed on this machine.
 * The real backend code (Servlets, DAOs, Services) is fully written in /src/main/java.
 */
(function() {
    'use strict';
    console.info('%c🍽️ SharePlate running in DEMO MODE (localStorage backend)', 'color:#10b981;font-weight:bold;font-size:14px');

    const STORAGE_KEY = 'shareplate_db';
    let db = null;

    // ===== SEED DATA =====
    function seedData() {
        const now = new Date().toISOString();
        return {
            users: [
                {userId:1,fullName:'Rajesh Kumar',email:'admin@shareplate.com',passwordHash:'hashed',phone:'+919876543210',role:'ADMIN',accountStatus:'ACTIVE',createdAt:now},
                {userId:2,fullName:'Priya Sharma',email:'priya.sharma@gmail.com',passwordHash:'hashed',phone:'+919876543211',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:3,fullName:'Amit Patel',email:'amit.patel@gmail.com',passwordHash:'hashed',phone:'+919876543212',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:4,fullName:'Sunita Deshmukh',email:'sunita.d@gmail.com',passwordHash:'hashed',phone:'+919876543213',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:5,fullName:'Vikram Joshi',email:'vikram.j@gmail.com',passwordHash:'hashed',phone:'+919876543214',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:6,fullName:'Meera Kulkarni',email:'meera.k@gmail.com',passwordHash:'hashed',phone:'+919876543215',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:7,fullName:'Rohit Gaikwad',email:'rohit.g@gmail.com',passwordHash:'hashed',phone:'+919876543216',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:8,fullName:'Anjali Bhosale',email:'anjali.b@gmail.com',passwordHash:'hashed',phone:'+919876543217',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:9,fullName:'Deepak Sawant',email:'deepak.s@gmail.com',passwordHash:'hashed',phone:'+919876543218',role:'DONOR',accountStatus:'ACTIVE',createdAt:now},
                {userId:10,fullName:'Ravi Patil',email:'ravi.patil@feedindia.org',passwordHash:'hashed',phone:'+919876543219',role:'NGO',accountStatus:'ACTIVE',createdAt:now},
                {userId:11,fullName:'Neha Deshpande',email:'neha.d@annapoorna.org',passwordHash:'hashed',phone:'+919876543220',role:'NGO',accountStatus:'ACTIVE',createdAt:now},
                {userId:12,fullName:'Sanjay More',email:'sanjay.m@foodforall.org',passwordHash:'hashed',phone:'+919876543221',role:'NGO',accountStatus:'ACTIVE',createdAt:now},
                {userId:13,fullName:'Kavita Jadhav',email:'kavita.j@hungerfree.org',passwordHash:'hashed',phone:'+919876543222',role:'NGO',accountStatus:'ACTIVE',createdAt:now},
                {userId:14,fullName:'Arjun Shinde',email:'arjun.s@mealsofhope.org',passwordHash:'hashed',phone:'+919876543223',role:'NGO',accountStatus:'ACTIVE',createdAt:now},
                {userId:15,fullName:'Siddharth Pawar',email:'siddharth.p@gmail.com',passwordHash:'hashed',phone:'+919876543224',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:16,fullName:'Pooja Rane',email:'pooja.r@gmail.com',passwordHash:'hashed',phone:'+919876543225',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:17,fullName:'Akash Chavan',email:'akash.c@gmail.com',passwordHash:'hashed',phone:'+919876543226',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:18,fullName:'Ritika Nair',email:'ritika.n@gmail.com',passwordHash:'hashed',phone:'+919876543227',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:19,fullName:'Manish Thorat',email:'manish.t@gmail.com',passwordHash:'hashed',phone:'+919876543228',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:20,fullName:'Divya Kadam',email:'divya.k@gmail.com',passwordHash:'hashed',phone:'+919876543229',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:21,fullName:'Omkar Mane',email:'omkar.m@gmail.com',passwordHash:'hashed',phone:'+919876543230',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:22,fullName:'Sneha Ghosh',email:'sneha.g@gmail.com',passwordHash:'hashed',phone:'+919876543231',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:23,fullName:'Varun Pillai',email:'varun.p@gmail.com',passwordHash:'hashed',phone:'+919876543232',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now},
                {userId:24,fullName:'Tanvi Kale',email:'tanvi.k@gmail.com',passwordHash:'hashed',phone:'+919876543233',role:'VOLUNTEER',accountStatus:'ACTIVE',createdAt:now}
            ],
            donors: [
                {donorId:2,organizationName:"Sharma's Kitchen",donorType:'RESTAURANT',address:'Andheri West',city:'Mumbai'},
                {donorId:3,organizationName:'Green Garden Cafe',donorType:'CAFE',address:'Koregaon Park',city:'Pune'},
                {donorId:4,organizationName:'Royal Caterers',donorType:'CATERER',address:'Dharampeth',city:'Nagpur'},
                {donorId:5,organizationName:'Hotel Maharaja',donorType:'HOTEL',address:'Juhu',city:'Mumbai'},
                {donorId:6,organizationName:'Fresh Mart',donorType:'SUPERMARKET',address:'Thane West',city:'Thane'},
                {donorId:7,organizationName:'Taste of India',donorType:'RESTAURANT',address:'FC Road',city:'Pune'},
                {donorId:8,organizationName:'Sweet Delights Bakery',donorType:'CAFE',address:'College Road',city:'Nashik'},
                {donorId:9,organizationName:'Sawant Farms',donorType:'INDIVIDUAL',address:'Panhala',city:'Kolhapur'}
            ],
            ngos: [
                {ngoId:10,organizationName:'Feed India Foundation',registrationNumber:'NGOF001',serviceArea:'Mumbai & Thane',approvalStatus:'APPROVED',reviewedAt:now},
                {ngoId:11,organizationName:'Annapoorna Trust',registrationNumber:'NGOA002',serviceArea:'Pune & Pimpri-Chinchwad',approvalStatus:'APPROVED',reviewedAt:now},
                {ngoId:12,organizationName:'Food For All NGO',registrationNumber:'NGOF003',serviceArea:'Mumbai & Navi Mumbai',approvalStatus:'APPROVED',reviewedAt:now},
                {ngoId:13,organizationName:'Hunger Free Maharashtra',registrationNumber:'NGOH004',serviceArea:'Nagpur & Wardha',approvalStatus:'PENDING',reviewedAt:null},
                {ngoId:14,organizationName:'Meals of Hope',registrationNumber:'NGOM005',serviceArea:'Nashik & Ahmednagar',approvalStatus:'REJECTED',reviewedAt:now}
            ],
            volunteers: [
                {volunteerId:15,availabilityStatus:'AVAILABLE',serviceArea:'Mumbai'},
                {volunteerId:16,availabilityStatus:'AVAILABLE',serviceArea:'Pune'},
                {volunteerId:17,availabilityStatus:'BUSY',serviceArea:'Mumbai'},
                {volunteerId:18,availabilityStatus:'AVAILABLE',serviceArea:'Thane'},
                {volunteerId:19,availabilityStatus:'OFFLINE',serviceArea:'Nagpur'},
                {volunteerId:20,availabilityStatus:'AVAILABLE',serviceArea:'Pune'},
                {volunteerId:21,availabilityStatus:'BUSY',serviceArea:'Nashik'},
                {volunteerId:22,availabilityStatus:'AVAILABLE',serviceArea:'Mumbai'},
                {volunteerId:23,availabilityStatus:'AVAILABLE',serviceArea:'Kolhapur'},
                {volunteerId:24,availabilityStatus:'OFFLINE',serviceArea:'Pune'}
            ],
            donations: [
                {donationId:1,donorId:2,foodName:'Paneer Butter Masala',category:'COOKED_MEALS',description:'Freshly prepared restaurant-style paneer dish',quantity:25,unit:'PLATES',preparedAt:'2024-01-15T10:00:00',safeUntil:'2024-01-15T18:00:00',pickupAddress:"Sharma Kitchen, Andheri West, Mumbai",storageNotes:'Keep refrigerated',status:'FULLY_ALLOCATED',createdAt:now,updatedAt:now},
                {donationId:2,donorId:3,foodName:'Organic Salad Mix',category:'VEGETABLES',description:'Fresh organic vegetable salad mix',quantity:15,unit:'KG',preparedAt:'2024-01-15T08:00:00',safeUntil:'2024-01-16T08:00:00',pickupAddress:'Green Garden Cafe, Koregaon Park, Pune',storageNotes:'Store in cool place',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:3,donorId:4,foodName:'Wedding Buffet Surplus',category:'COOKED_MEALS',description:'Mixed vegetarian dishes from wedding catering',quantity:50,unit:'PLATES',preparedAt:'2024-01-14T19:00:00',safeUntil:'2024-01-15T06:00:00',pickupAddress:'Royal Caterers, Dharampeth, Nagpur',storageNotes:'Consume immediately',status:'EXPIRED',createdAt:now,updatedAt:now},
                {donationId:4,donorId:5,foodName:'Breakfast Buffet Items',category:'COOKED_MEALS',description:'Idli, dosa, upma, poha from morning buffet',quantity:30,unit:'PLATES',preparedAt:'2024-01-16T07:00:00',safeUntil:'2024-01-16T14:00:00',pickupAddress:'Hotel Maharaja, Juhu, Mumbai',storageNotes:'Best consumed fresh',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:5,donorId:6,foodName:'Fresh Fruits Assortment',category:'FRUITS',description:'Apples, bananas, oranges — near sell-by date',quantity:40,unit:'KG',preparedAt:'2024-01-15T06:00:00',safeUntil:'2024-01-18T06:00:00',pickupAddress:'Fresh Mart, Thane West',storageNotes:'Room temperature',status:'PARTIALLY_ALLOCATED',createdAt:now,updatedAt:now},
                {donationId:6,donorId:7,foodName:'Dal Khichdi',category:'COOKED_MEALS',description:'Nutritious dal khichdi prepared for lunch service',quantity:20,unit:'KG',preparedAt:'2024-01-16T11:00:00',safeUntil:'2024-01-16T20:00:00',pickupAddress:'Taste of India, FC Road, Pune',storageNotes:'Keep warm',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:7,donorId:8,foodName:'Assorted Bread Loaves',category:'BREAD',description:'Whole wheat, multigrain, and white bread loaves',quantity:30,unit:'PIECES',preparedAt:'2024-01-16T05:00:00',safeUntil:'2024-01-18T05:00:00',pickupAddress:'Sweet Delights Bakery, College Road, Nashik',storageNotes:'Store in dry place',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:8,donorId:9,foodName:'Fresh Vegetables Basket',category:'VEGETABLES',description:'Tomatoes, onions, potatoes, carrots from farm',quantity:60,unit:'KG',preparedAt:'2024-01-16T06:00:00',safeUntil:'2024-01-19T06:00:00',pickupAddress:'Sawant Farms, Panhala, Kolhapur',storageNotes:'Cool dry storage',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:9,donorId:2,foodName:'Butter Naan and Roti',category:'BREAD',description:'Freshly baked naan and roti from tandoor',quantity:50,unit:'PIECES',preparedAt:'2024-01-16T12:00:00',safeUntil:'2024-01-16T22:00:00',pickupAddress:"Sharma Kitchen, Andheri West, Mumbai",storageNotes:'Best consumed warm',status:'PARTIALLY_ALLOCATED',createdAt:now,updatedAt:now},
                {donationId:10,donorId:5,foodName:'Packaged Snacks',category:'PACKAGED_FOOD',description:'Chips, namkeen, biscuit packets',quantity:100,unit:'PACKETS',preparedAt:'2024-01-10T00:00:00',safeUntil:'2024-03-10T00:00:00',pickupAddress:'Hotel Maharaja, Juhu, Mumbai',storageNotes:'Room temperature',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:11,donorId:8,foodName:'Cupcakes and Pastries',category:'BAKERY',description:'Assorted cupcakes and cream pastries',quantity:24,unit:'PIECES',preparedAt:'2024-01-16T09:00:00',safeUntil:'2024-01-17T09:00:00',pickupAddress:'Sweet Delights Bakery, College Road, Nashik',storageNotes:'Refrigerate',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:12,donorId:3,foodName:'Cold Pressed Juices',category:'BEVERAGES',description:'Orange, apple, and mixed fruit juices',quantity:20,unit:'LITRES',preparedAt:'2024-01-16T07:00:00',safeUntil:'2024-01-17T07:00:00',pickupAddress:'Green Garden Cafe, Koregaon Park, Pune',storageNotes:'Keep refrigerated',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:13,donorId:6,foodName:'Milk and Curd',category:'DAIRY',description:'Fresh pasteurized milk and homemade curd',quantity:15,unit:'LITRES',preparedAt:'2024-01-16T05:00:00',safeUntil:'2024-01-17T17:00:00',pickupAddress:'Fresh Mart, Thane West',storageNotes:'Must refrigerate',status:'AVAILABLE',createdAt:now,updatedAt:now},
                {donationId:14,donorId:7,foodName:'Veg Biryani',category:'COOKED_MEALS',description:'Aromatic vegetable biryani with raita',quantity:35,unit:'KG',preparedAt:'2024-01-16T12:00:00',safeUntil:'2024-01-16T23:00:00',pickupAddress:'Taste of India, FC Road, Pune',storageNotes:'Keep warm or refrigerate',status:'FULLY_ALLOCATED',createdAt:now,updatedAt:now},
                {donationId:15,donorId:4,foodName:'Party Snacks Platter',category:'PACKAGED_FOOD',description:'Samosa, kachori, vada pav from party order',quantity:40,unit:'PIECES',preparedAt:'2024-01-16T16:00:00',safeUntil:'2024-01-17T04:00:00',pickupAddress:'Royal Caterers, Dharampeth, Nagpur',storageNotes:'Consume within hours',status:'WITHDRAWN',createdAt:now,updatedAt:now}
            ],
            requests: [
                {requestId:1,donationId:1,ngoId:10,requestedQuantity:25,requestDate:now,status:'FULFILLED',updatedAt:now},
                {requestId:2,donationId:5,ngoId:10,requestedQuantity:15,requestDate:now,status:'APPROVED',updatedAt:now},
                {requestId:3,donationId:2,ngoId:11,requestedQuantity:10,requestDate:now,status:'PENDING',updatedAt:now},
                {requestId:4,donationId:4,ngoId:12,requestedQuantity:20,requestDate:now,status:'APPROVED',updatedAt:now},
                {requestId:5,donationId:9,ngoId:10,requestedQuantity:30,requestDate:now,status:'APPROVED',updatedAt:now},
                {requestId:6,donationId:6,ngoId:11,requestedQuantity:15,requestDate:now,status:'PENDING',updatedAt:now},
                {requestId:7,donationId:14,ngoId:12,requestedQuantity:35,requestDate:now,status:'FULFILLED',updatedAt:now},
                {requestId:8,donationId:7,ngoId:10,requestedQuantity:20,requestDate:now,status:'PENDING',updatedAt:now},
                {requestId:9,donationId:8,ngoId:11,requestedQuantity:30,requestDate:now,status:'APPROVED',updatedAt:now},
                {requestId:10,donationId:10,ngoId:12,requestedQuantity:50,requestDate:now,status:'PENDING',updatedAt:now},
                {requestId:11,donationId:13,ngoId:10,requestedQuantity:10,requestDate:now,status:'REJECTED',updatedAt:now},
                {requestId:12,donationId:12,ngoId:11,requestedQuantity:15,requestDate:now,status:'CANCELLED',updatedAt:now}
            ],
            deliveries: [
                {deliveryId:1,requestId:1,volunteerId:15,scheduledPickup:'2024-01-15T14:00:00',pickedUpAt:'2024-01-15T14:30:00',deliveredAt:'2024-01-15T15:45:00',status:'DELIVERED',failureReason:null,createdAt:now},
                {deliveryId:2,requestId:2,volunteerId:17,scheduledPickup:'2024-01-16T10:00:00',pickedUpAt:'2024-01-16T10:15:00',deliveredAt:null,status:'PICKED_UP',failureReason:null,createdAt:now},
                {deliveryId:3,requestId:4,volunteerId:15,scheduledPickup:'2024-01-16T11:00:00',pickedUpAt:null,deliveredAt:null,status:'ACCEPTED',failureReason:null,createdAt:now},
                {deliveryId:4,requestId:5,volunteerId:22,scheduledPickup:'2024-01-16T15:00:00',pickedUpAt:null,deliveredAt:null,status:'ASSIGNED',failureReason:null,createdAt:now},
                {deliveryId:5,requestId:7,volunteerId:16,scheduledPickup:'2024-01-16T14:00:00',pickedUpAt:'2024-01-16T14:20:00',deliveredAt:'2024-01-16T15:30:00',status:'DELIVERED',failureReason:null,createdAt:now},
                {deliveryId:6,requestId:9,volunteerId:18,scheduledPickup:'2024-01-16T17:00:00',pickedUpAt:null,deliveredAt:null,status:'ASSIGNED',failureReason:null,createdAt:now},
                {deliveryId:7,requestId:4,volunteerId:21,scheduledPickup:'2024-01-16T11:00:00',pickedUpAt:null,deliveredAt:null,status:'DECLINED',failureReason:'Vehicle breakdown',createdAt:now},
                {deliveryId:8,requestId:1,volunteerId:23,scheduledPickup:'2024-01-15T14:00:00',pickedUpAt:'2024-01-15T14:10:00',deliveredAt:null,status:'FAILED',failureReason:'Recipient location was closed',createdAt:now}
            ],
            activityLogs: [
                {logId:1,userId:1,action:'USER_REGISTERED',entityType:'USER',entityId:1,createdAt:now},
                {logId:2,userId:2,action:'DONATION_CREATED',entityType:'FOOD_DONATION',entityId:1,createdAt:now},
                {logId:3,userId:10,action:'REQUEST_SUBMITTED',entityType:'FOOD_REQUEST',entityId:1,createdAt:now},
                {logId:4,userId:1,action:'NGO_APPROVED',entityType:'NGO',entityId:10,createdAt:now},
                {logId:5,userId:1,action:'DELIVERY_ASSIGNED',entityType:'DELIVERY',entityId:1,createdAt:now},
                {logId:6,userId:15,action:'DELIVERY_COMPLETED',entityType:'DELIVERY',entityId:1,createdAt:now},
                {logId:7,userId:4,action:'DONATION_WITHDRAWN',entityType:'FOOD_DONATION',entityId:15,createdAt:now}
            ],
            session: null,
            nextIds: {user:25,donation:16,request:13,delivery:9,log:8}
        };
    }

    function loadDb() {
        if (db) return db;
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            if (raw) { db = JSON.parse(raw); return db; }
        } catch(e) {}
        db = seedData();
        saveDb();
        return db;
    }
    function saveDb() { localStorage.setItem(STORAGE_KEY, JSON.stringify(db)); }
    function getUser(id) { return loadDb().users.find(u => u.userId === id); }
    function getDonor(id) { return loadDb().donors.find(d => d.donorId === id); }
    function getNgo(id) { return loadDb().ngos.find(n => n.ngoId === id); }
    function getVolunteer(id) { return loadDb().volunteers.find(v => v.volunteerId === id); }

    function enrichDonation(d) {
        const donor = getDonor(d.donorId);
        const user = getUser(d.donorId);
        return {...d, donorName: user ? user.fullName : '', organizationName: donor ? donor.organizationName : ''};
    }
    function enrichRequest(r) {
        const don = loadDb().donations.find(d => d.donationId === r.donationId);
        const ngo = getNgo(r.ngoId);
        const ngoUser = getUser(r.ngoId);
        return {...r, donationName: don ? don.foodName : '', foodCategory: don ? don.category : '',
            ngoName: ngo ? ngo.organizationName : '', ngoContactName: ngoUser ? ngoUser.fullName : ''};
    }
    function enrichDelivery(d) {
        const req = loadDb().requests.find(r => r.requestId === d.requestId);
        const vol = getUser(d.volunteerId);
        const don = req ? loadDb().donations.find(dn => dn.donationId === req.donationId) : null;
        const ngo = req ? getNgo(req.ngoId) : null;
        const donorUser = don ? getUser(don.donorId) : null;
        return {...d, volunteerName: vol ? vol.fullName : '', donationName: don ? don.foodName : '',
            ngoName: ngo ? ngo.organizationName : '', pickupAddress: don ? don.pickupAddress : '',
            donorName: donorUser ? donorUser.fullName : ''};
    }
    function enrichLog(l) {
        const u = getUser(l.userId);
        return {...l, userName: u ? u.fullName : 'System'};
    }
    function enrichVolunteer(v) {
        const u = getUser(v.volunteerId);
        return {...v, user: u || {}};
    }
    function enrichDonorObj(d) {
        const u = getUser(d.donorId);
        return {...d, user: u || {}};
    }
    function enrichNgoObj(n) {
        const u = getUser(n.ngoId);
        return {...n, user: u || {}};
    }

    function addLog(userId, action, entityType, entityId) {
        loadDb();
        db.activityLogs.push({logId: db.nextIds.log++, userId, action, entityType, entityId, createdAt: new Date().toISOString()});
        saveDb();
    }

    function json(data, status=200) {
        return new Response(JSON.stringify(data), {status, headers:{'Content-Type':'application/json'}});
    }
    function err(msg, status=400) {
        return new Response(JSON.stringify({error:msg}), {status, headers:{'Content-Type':'application/json'}});
    }

    // ===== ROUTE HANDLER =====
    function route(method, path, body) {
        loadDb();
        const p = path.replace(/\/+$/,''); // trim trailing slash
        const parts = p.split('/').filter(Boolean); // e.g. ['auth','login']

        // ----- AUTH -----
        if (parts[0] === 'auth') {
            if (method === 'POST' && parts[1] === 'login') {
                const u = db.users.find(x => x.email === body.email);
                if (!u || body.password !== 'password123') return err('Invalid email or password');
                db.session = {userId:u.userId, userRole:u.role, userName:u.fullName, userEmail:u.email};
                saveDb();
                const profile = buildProfile(u.userId);
                return json(profile);
            }
            if (method === 'POST' && parts[1] === 'register') {
                if (db.users.find(x => x.email === body.email)) return err('Email is already registered',409);
                const id = db.nextIds.user++;
                const u = {userId:id,fullName:body.fullName,email:body.email,passwordHash:'hashed',phone:body.phone||'',role:(body.role||'DONOR').toUpperCase(),accountStatus:'ACTIVE',createdAt:new Date().toISOString()};
                db.users.push(u);
                if (u.role==='DONOR') db.donors.push({donorId:id,organizationName:body.organizationName||'',donorType:body.donorType||'OTHER',address:body.address||'',city:body.city||''});
                if (u.role==='NGO') db.ngos.push({ngoId:id,organizationName:body.organizationName||'',registrationNumber:body.registrationNumber||'',serviceArea:body.serviceArea||'',approvalStatus:'PENDING',reviewedAt:null});
                if (u.role==='VOLUNTEER') db.volunteers.push({volunteerId:id,availabilityStatus:'AVAILABLE',serviceArea:body.serviceArea||''});
                db.session = {userId:id,userRole:u.role,userName:u.fullName,userEmail:u.email};
                addLog(id,'USER_REGISTERED','USER',id);
                saveDb();
                return json(buildProfile(id),201);
            }
            if (method === 'POST' && parts[1] === 'logout') {
                db.session = null; saveDb();
                return json({message:'Logged out successfully'});
            }
            if (method === 'GET' && parts[1] === 'me') {
                if (!db.session) return err('Not authenticated',401);
                return json(buildProfile(db.session.userId));
            }
        }

        // Guard auth for everything below
        if (!db.session && parts[0] !== 'dashboard') return err('Not authenticated',401);
        const me = db.session || {};

        // ----- DONORS -----
        if (parts[0] === 'donors') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const d = getDonor(id); return d ? json(enrichDonorObj(d)) : err('Not found',404); }
                return json(db.donors.map(enrichDonorObj));
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const d = getDonor(id);
                if (!d) return err('Not found',404);
                if (body.organizationName) d.organizationName = body.organizationName;
                if (body.donorType) d.donorType = body.donorType;
                if (body.address) d.address = body.address;
                if (body.city) d.city = body.city;
                saveDb(); return json(enrichDonorObj(d));
            }
        }

        // ----- NGOS -----
        if (parts[0] === 'ngos') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const n = getNgo(id); return n ? json(enrichNgoObj(n)) : err('Not found',404); }
                const st = new URL('http://x?'+path.split('?')[1]||'').searchParams.get('status');
                let list = db.ngos; if (st) list = list.filter(n=>n.approvalStatus===st);
                return json(list.map(enrichNgoObj));
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const n = getNgo(id);
                if (!n) return err('Not found',404);
                if (parts[2] === 'approval') {
                    n.approvalStatus = body.status; n.reviewedAt = new Date().toISOString();
                    addLog(me.userId, body.status==='APPROVED'?'NGO_APPROVED':'NGO_REJECTED','NGO',id);
                    saveDb(); return json(enrichNgoObj(n));
                }
                if (body.organizationName) n.organizationName = body.organizationName;
                if (body.registrationNumber) n.registrationNumber = body.registrationNumber;
                if (body.serviceArea) n.serviceArea = body.serviceArea;
                saveDb(); return json(enrichNgoObj(n));
            }
        }

        // ----- VOLUNTEERS -----
        if (parts[0] === 'volunteers') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const v = getVolunteer(id); return v ? json(enrichVolunteer(v)) : err('Not found',404); }
                return json(db.volunteers.map(enrichVolunteer));
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const v = getVolunteer(id);
                if (!v) return err('Not found',404);
                if (body.availabilityStatus) v.availabilityStatus = body.availabilityStatus;
                if (body.serviceArea) v.serviceArea = body.serviceArea;
                saveDb(); return json(enrichVolunteer(v));
            }
        }

        // ----- DONATIONS -----
        if (parts[0] === 'donations') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const d = db.donations.find(x=>x.donationId===id); return d ? json(enrichDonation(d)) : err('Not found',404); }
                let list = db.donations.map(enrichDonation);
                // query params via crude parse
                if (path.includes('donor_id=')) { const did = parseInt(path.split('donor_id=')[1]); list = list.filter(x=>x.donorId===did); }
                if (path.includes('status=')) { const s = path.split('status=')[1].split('&')[0]; list = list.filter(x=>x.status===s); }
                if (path.includes('category=')) { const c = path.split('category=')[1].split('&')[0]; list = list.filter(x=>x.category===c); }
                if (path.includes('search=')) { const q = decodeURIComponent(path.split('search=')[1].split('&')[0]).toLowerCase(); list = list.filter(x=>(x.foodName||'').toLowerCase().includes(q)); }
                return json(list);
            }
            if (method === 'POST') {
                const id = db.nextIds.donation++;
                const d = {donationId:id,donorId:me.userId,foodName:body.foodName,category:body.category,description:body.description||'',quantity:parseFloat(body.quantity),unit:body.unit||'KG',preparedAt:body.preparedAt,safeUntil:body.safeUntil,pickupAddress:body.pickupAddress||'',storageNotes:body.storageNotes||'',status:'AVAILABLE',createdAt:new Date().toISOString(),updatedAt:new Date().toISOString()};
                db.donations.push(d); addLog(me.userId,'DONATION_CREATED','FOOD_DONATION',id); saveDb();
                return json(enrichDonation(d),201);
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const d = db.donations.find(x=>x.donationId===id);
                if (!d) return err('Not found',404);
                if (parts[2]==='withdraw') { d.status='WITHDRAWN'; d.updatedAt=new Date().toISOString(); addLog(me.userId,'DONATION_WITHDRAWN','FOOD_DONATION',id); saveDb(); return json({message:'Withdrawn'}); }
                if (body.foodName) d.foodName=body.foodName; if (body.category) d.category=body.category;
                if (body.description!==undefined) d.description=body.description; if (body.quantity) d.quantity=parseFloat(body.quantity);
                if (body.unit) d.unit=body.unit; if (body.preparedAt) d.preparedAt=body.preparedAt;
                if (body.safeUntil) d.safeUntil=body.safeUntil; if (body.pickupAddress) d.pickupAddress=body.pickupAddress;
                if (body.storageNotes!==undefined) d.storageNotes=body.storageNotes;
                d.updatedAt=new Date().toISOString(); addLog(me.userId,'DONATION_UPDATED','FOOD_DONATION',id); saveDb();
                return json(enrichDonation(d));
            }
            if (method === 'DELETE' && parts[1]) {
                const id = parseInt(parts[1]);
                const idx = db.donations.findIndex(x=>x.donationId===id);
                if (idx<0) return err('Not found',404);
                if (db.requests.some(r=>r.donationId===id)) return err('Cannot delete donation that has requests',409);
                db.donations.splice(idx,1); addLog(me.userId,'DONATION_DELETED','FOOD_DONATION',id); saveDb();
                return json({message:'Deleted'});
            }
        }

        // ----- REQUESTS -----
        if (parts[0] === 'requests') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const r = db.requests.find(x=>x.requestId===id); return r ? json(enrichRequest(r)) : err('Not found',404); }
                let list = db.requests.map(enrichRequest);
                if (path.includes('ngo_id=')) { const nid = parseInt(path.split('ngo_id=')[1]); list = list.filter(x=>x.ngoId===nid); }
                if (path.includes('donation_id=')) { const did = parseInt(path.split('donation_id=')[1]); list = list.filter(x=>x.donationId===did); }
                if (path.includes('status=')) { const s = path.split('status=')[1].split('&')[0]; list = list.filter(x=>x.status===s); }
                return json(list);
            }
            if (method === 'POST') {
                const id = db.nextIds.request++;
                const r = {requestId:id,donationId:body.donationId,ngoId:me.userId,requestedQuantity:parseFloat(body.requestedQuantity),requestDate:new Date().toISOString(),status:'PENDING',updatedAt:new Date().toISOString()};
                db.requests.push(r); addLog(me.userId,'REQUEST_SUBMITTED','FOOD_REQUEST',id); saveDb();
                return json(enrichRequest(r),201);
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const r = db.requests.find(x=>x.requestId===id);
                if (!r) return err('Not found',404);
                if (parts[2]==='approve') { r.status='APPROVED'; r.updatedAt=new Date().toISOString(); addLog(me.userId,'REQUEST_APPROVED','FOOD_REQUEST',id); saveDb(); return json({message:'Approved'}); }
                if (parts[2]==='reject') { r.status='REJECTED'; r.updatedAt=new Date().toISOString(); addLog(me.userId,'REQUEST_REJECTED','FOOD_REQUEST',id); saveDb(); return json({message:'Rejected'}); }
                if (parts[2]==='cancel') { r.status='CANCELLED'; r.updatedAt=new Date().toISOString(); addLog(me.userId,'REQUEST_CANCELLED','FOOD_REQUEST',id); saveDb(); return json({message:'Cancelled'}); }
                saveDb(); return json(enrichRequest(r));
            }
            if (method === 'DELETE' && parts[1]) {
                const id = parseInt(parts[1]);
                const idx = db.requests.findIndex(x=>x.requestId===id);
                if (idx<0) return err('Not found',404);
                db.requests.splice(idx,1); saveDb(); return json({message:'Deleted'});
            }
        }

        // ----- DELIVERIES -----
        if (parts[0] === 'deliveries') {
            if (method === 'GET') {
                const id = parseInt(parts[1]);
                if (id > 0) { const d = db.deliveries.find(x=>x.deliveryId===id); return d ? json(enrichDelivery(d)) : err('Not found',404); }
                let list = db.deliveries.map(enrichDelivery);
                if (path.includes('volunteer_id=')) { const vid = parseInt(path.split('volunteer_id=')[1]); list = list.filter(x=>x.volunteerId===vid); }
                if (path.includes('status=')) { const s = path.split('status=')[1].split('&')[0]; list = list.filter(x=>x.status===s); }
                return json(list);
            }
            if (method === 'POST') {
                const id = db.nextIds.delivery++;
                const d = {deliveryId:id,requestId:body.requestId,volunteerId:body.volunteerId,scheduledPickup:body.scheduledPickup,pickedUpAt:null,deliveredAt:null,status:'ASSIGNED',failureReason:null,createdAt:new Date().toISOString()};
                db.deliveries.push(d); addLog(me.userId,'DELIVERY_ASSIGNED','DELIVERY',id); saveDb();
                return json(enrichDelivery(d),201);
            }
            if (method === 'PUT' && parts[1]) {
                const id = parseInt(parts[1]); const d = db.deliveries.find(x=>x.deliveryId===id);
                if (!d) return err('Not found',404);
                const act = parts[2];
                if (act==='accept') { d.status='ACCEPTED'; addLog(me.userId,'DELIVERY_ACCEPTED','DELIVERY',id); }
                else if (act==='decline') { d.status='DECLINED'; d.failureReason=body&&body.reason||''; addLog(me.userId,'DELIVERY_DECLINED','DELIVERY',id); const v=getVolunteer(d.volunteerId); if(v) v.availabilityStatus='AVAILABLE'; }
                else if (act==='pickup') { d.status='PICKED_UP'; d.pickedUpAt=new Date().toISOString(); addLog(me.userId,'DELIVERY_PICKED_UP','DELIVERY',id); }
                else if (act==='complete') { d.status='DELIVERED'; d.deliveredAt=new Date().toISOString(); addLog(me.userId,'DELIVERY_COMPLETED','DELIVERY',id); const req=db.requests.find(r=>r.requestId===d.requestId); if(req) req.status='FULFILLED'; const v=getVolunteer(d.volunteerId); if(v) v.availabilityStatus='AVAILABLE'; }
                else if (act==='fail') { d.status='FAILED'; d.failureReason=body&&body.failureReason||''; addLog(me.userId,'DELIVERY_FAILED','DELIVERY',id); const v=getVolunteer(d.volunteerId); if(v) v.availabilityStatus='AVAILABLE'; }
                saveDb(); return json({message:'Updated'});
            }
        }

        // ----- DASHBOARD -----
        if (parts[0] === 'dashboard') {
            if (parts[1] === 'stats') {
                const stats = {
                    totalDonors: db.donors.length,
                    approvedNgos: db.ngos.filter(n=>n.approvalStatus==='APPROVED').length,
                    availableDonations: db.donations.filter(d=>['AVAILABLE','PARTIALLY_ALLOCATED'].includes(d.status)).length,
                    pendingRequests: db.requests.filter(r=>r.status==='PENDING').length,
                    activeDeliveries: db.deliveries.filter(d=>['ASSIGNED','ACCEPTED','PICKED_UP'].includes(d.status)).length,
                    completedDeliveries: db.deliveries.filter(d=>d.status==='DELIVERED').length,
                    failedDeliveries: db.deliveries.filter(d=>d.status==='FAILED').length,
                    totalDonations: db.donations.length,
                    totalQuantityDonated: db.donations.filter(d=>d.status!=='WITHDRAWN').reduce((s,d)=>s+d.quantity,0),
                    totalQuantityDelivered: db.deliveries.filter(d=>d.status==='DELIVERED').reduce((s,d)=>{const r=db.requests.find(x=>x.requestId===d.requestId);return s+(r?r.requestedQuantity:0);},0),
                    donationsByCategory:{}, deliveryStatusDistribution:{}
                };
                db.donations.forEach(d=>{stats.donationsByCategory[d.category]=(stats.donationsByCategory[d.category]||0)+1;});
                db.deliveries.forEach(d=>{stats.deliveryStatusDistribution[d.status]=(stats.deliveryStatusDistribution[d.status]||0)+1;});
                return json(stats);
            }
            if (parts[1] === 'recent-activity') {
                return json(db.activityLogs.slice(-20).reverse().map(enrichLog));
            }
        }

        // ----- ACTIVITY LOGS -----
        if (parts[0] === 'activity-logs') {
            return json(db.activityLogs.slice().reverse().map(enrichLog));
        }

        return err('Not found', 404);
    }

    function buildProfile(userId) {
        const u = getUser(userId);
        if (!u) return null;
        const p = {userId:u.userId,fullName:u.fullName,email:u.email,phone:u.phone,role:u.role,accountStatus:u.accountStatus,createdAt:u.createdAt};
        if (u.role==='DONOR') { const d=getDonor(userId); if(d){p.organizationName=d.organizationName;p.donorType=d.donorType;p.address=d.address;p.city=d.city;}}
        if (u.role==='NGO') { const n=getNgo(userId); if(n){p.organizationName=n.organizationName;p.registrationNumber=n.registrationNumber;p.serviceArea=n.serviceArea;p.approvalStatus=n.approvalStatus;p.reviewedAt=n.reviewedAt;}}
        if (u.role==='VOLUNTEER') { const v=getVolunteer(userId); if(v){p.availabilityStatus=v.availabilityStatus;p.serviceArea=v.serviceArea;}}
        return p;
    }

    // ===== FETCH INTERCEPTOR =====
    const originalFetch = window.fetch;
    const API_PREFIX = '/shareplate/api/';

    window.fetch = async function(input, init) {
        const url = typeof input === 'string' ? input : input.url;
        const idx = url.indexOf(API_PREFIX);
        if (idx < 0) return originalFetch.apply(this, arguments);

        const apiPath = url.substring(idx + API_PREFIX.length);
        const method = (init && init.method || 'GET').toUpperCase();
        let body = null;
        if (init && init.body) {
            try { body = JSON.parse(init.body); } catch(e) { body = {}; }
        }

        // Small delay to feel realistic
        await new Promise(r => setTimeout(r, 80));
        return route(method, apiPath, body);
    };

    // Pre-load DB
    loadDb();
})();
